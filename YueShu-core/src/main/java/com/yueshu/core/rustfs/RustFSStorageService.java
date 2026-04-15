package com.yueshu.core.rustfs;

import com.yueshu.core.common.MimeTypeConstants;
import com.yueshu.core.context.UserContext;
import com.yueshu.core.rustfs.dto.PresignedUploadResponse;
import com.yueshu.core.rustfs.dto.UploadRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import software.amazon.awssdk.core.sync.RequestBody;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RustFSStorageService {
    @Autowired
    private S3Client s3Client;

    @Autowired
    private S3Presigner s3Presigner;

    @Value("${rustfs.endpoint}")
    private String endpoint;

    @Value("${rustfs.bucket}")
    private String bucketName;

    @Value("${rustfs.expiration-minute}")
    private Integer expirationMinute;

    @Autowired
    private SysFileRecordService fileRecordService;

    @Value("${rustfs.upload-size}")
    private Integer maxFileSize;

    @Value("${rustfs.public-assets-dir:public-assets}")
    private String publicAssetsDir;

    /**
     * 落在 public-assets 目录下的对象：写入该 Cache-Control，后续 GET 时浏览器可按此缓存，减少重复流量
     */
    @Value("${rustfs.public-object-cache-control:public, max-age=31536000}")
    private String publicObjectCacheControl;

    /**
     * 上传文件到 RustFS
     *
     * @return 预签名 URL；公开目录对象另返回 putCacheControl，客户端 PUT 必须带上
     */
    @Transactional(rollbackFor = Exception.class)
    public PresignedUploadResponse getPresignedUploadUrl(UploadRequest uploadRequest) {
        if (uploadRequest.getFileSize() > maxFileSize) {
            throw new IllegalArgumentException("文件过大请检查大小");
        }
        if (!MimeTypeConstants.checkMimeType(uploadRequest.getContentType())) {
            throw new IllegalArgumentException("不支持上传此类型文件");
        }
        String filePath = generateObjectKey(uploadRequest.getBizModule(), uploadRequest.getUserPrivate(), uploadRequest.getFileName());

        SysFileRecord record = SysFileRecord.builder()
                .contentType(uploadRequest.getContentType())
                .fileName(uploadRequest.getFileName())
                .fileSize(uploadRequest.getFileSize())
                .bizModule(uploadRequest.getBizModule())
                .filePath(filePath)
                .bizId(uploadRequest.getBizId())
                .uploadStatus(false)
                .build();

        fileRecordService.saveRecord(record);

        // 4. 构建 S3 PutObjectRequest（不签 content-length，避免客户端长度与签名不一致）
        PutObjectRequest.Builder putBuilder = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(filePath)
                .contentType(uploadRequest.getContentType());
        String putCacheControl = null;
        if (isInPublicAssetsDir(filePath) && publicObjectCacheControl != null && !publicObjectCacheControl.isBlank()) {
            putCacheControl = publicObjectCacheControl.trim();
            putBuilder.cacheControl(putCacheControl);
        }
        PutObjectRequest putObjectRequest = putBuilder.build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(expirationMinute))
                .putObjectRequest(putObjectRequest)
                .build();

        PresignedPutObjectRequest presignedPut = s3Presigner.presignPutObject(presignRequest);
        return new PresignedUploadResponse(presignedPut.url().toString(), putCacheControl);
    }

    /**
     * 生成临时下载链接
     *
     * @param filePath 文件的路径
     * @return 文件的输入流
     */
    public String getDownloadUrl(String filePath) {
        return buildPresignedGetUrl(filePath, "attachment");
    }

    /**
     * 生成临时预览链接（inline）
     */
    public String getPreviewUrl(String filePath) {
        return buildPresignedGetUrl(filePath, "inline");
    }

    /**
     * 按 recordId 批量获取预览链接（inline）
     */
    public Map<Long, String> batchGetPreviewUrlByRecordIds(List<Long> recordIds) {
        if (recordIds == null || recordIds.isEmpty()) return Collections.emptyMap();
        List<Long> validIds = recordIds.stream().filter(id -> id != null && id > 0).distinct().toList();
        if (validIds.isEmpty()) return Collections.emptyMap();
        List<SysFileRecord> records = fileRecordService.listByIds(validIds);
        if (records == null || records.isEmpty()) return Collections.emptyMap();
        return records.stream()
                .filter(record -> record.getId() != null && record.getFilePath() != null && !record.getFilePath().isBlank())
                .collect(Collectors.toMap(
                        SysFileRecord::getId,
                        record -> resolvePreviewUrl(record.getFilePath()),
                        (left, right) -> left
                ));
    }

    /**
     * 按 filePath 批量获取预览链接：
     * - 命中 public-assets-dir：返回可直接访问的对象 URL
     * - 其他路径：返回预签名预览 URL（inline）
     * <p>
     * 浏览器是否缓存由「对象元数据 Cache-Control」决定，须在 PUT 上传时写入（见 {@link #getPresignedUploadUrl}），
     * 本方法仅拼 URL，无法单独加 HTTP 缓存头。
     */
    public Map<String, String> batchGetPreviewUrlByFilePaths(List<String> filePaths) {
        if (filePaths == null || filePaths.isEmpty()) return Collections.emptyMap();
        List<String> validPaths = filePaths.stream()
                .filter(path -> path != null && !path.isBlank())
                .distinct()
                .toList();
        if (validPaths.isEmpty()) return Collections.emptyMap();
        return validPaths.stream().collect(Collectors.toMap(
                path -> path,
                this::resolvePreviewUrl,
                (left, right) -> left
        ));
    }

    private String resolvePreviewUrl(String filePath) {
        if (isInPublicAssetsDir(filePath)) {
            return getObjectUrl(filePath);
        }
        return getPreviewUrl(filePath);
    }

    private boolean isInPublicAssetsDir(String filePath) {
        if (filePath == null || filePath.isBlank()) return false;
        String dir = normalizePathSegment(publicAssetsDir);
        if (dir.isEmpty()) return false;
        String normalizedPath = normalizePathSegment(filePath);
        return normalizedPath.equals(dir) || normalizedPath.startsWith(dir + "/");
    }

    private String normalizePathSegment(String path) {
        if (path == null) return "";
        String p = path.trim();
        while (p.startsWith("/")) p = p.substring(1);
        while (p.endsWith("/")) p = p.substring(0, p.length() - 1);
        return p;
    }

    private String buildPresignedGetUrl(String filePath, String contentDispositionType) {
        if (filePath == null || filePath.isBlank()) return null;
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(filePath)
                .responseContentDisposition(contentDispositionType)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .getObjectRequest(getRequest)
                .signatureDuration(Duration.ofMinutes(expirationMinute))
                .build();
        PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
        return presignedRequest.url().toString();
    }

    /**
     * 兜底校验：按 filePath 到桶内检查对象是否存在
     */
    public boolean existsObject(String filePath) {
        try {
            return existsObjectStrict(filePath);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 严格模式检查对象是否存在：
     * - 存在：true
     * - 明确不存在(404)：false
     * - 网络故障/服务异常：抛出异常（由调用方决定是否重试）
     */
    public boolean existsObjectStrict(String filePath) {
        try {
            s3Client.headObject(
                    HeadObjectRequest.builder()
                            .bucket(bucketName)
                            .key(filePath)
                            .build()
            );
            return true;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                return false;
            }
            throw e;
        }
    }

    /**
     * 删除桶内对象（幂等）
     */
    public void deleteObject(String filePath) {
        if (filePath == null || filePath.isBlank()) return;
        try {
            s3Client.deleteObject(
                    DeleteObjectRequest.builder()
                            .bucket(bucketName)
                            .key(filePath)
                            .build()
            );
        } catch (Exception ignored) {
            // 删除旧主图失败不阻塞后续绑定流程
        }
    }

    /**
     * 直接写入文本对象（用于系统初始化生成公共静态 JSON 等）
     */
    public void putTextObject(String filePath, String content, String contentType) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("filePath 不能为空");
        }
        String body = content == null ? "" : content;
        String type = (contentType == null || contentType.isBlank())
                ? "text/plain; charset=utf-8"
                : contentType;
        String cc =
                publicObjectCacheControl != null && !publicObjectCacheControl.isBlank()
                        ? publicObjectCacheControl.trim()
                        : "public, max-age=3600";
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(filePath)
                        .contentType(type)
                        .cacheControl(cc)
                        .build(),
                RequestBody.fromBytes(body.getBytes(StandardCharsets.UTF_8))
        );
    }

    /**
     * 内部使用：将 filePath 转成可直接访问的对象 URL（非预签名）
     */
    public String getObjectUrl(String filePath) {
        if (filePath == null || filePath.isBlank()) return null;
        String trimmedEndpoint = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
        String normalizedPath = filePath.startsWith("/") ? filePath.substring(1) : filePath;
        return trimmedEndpoint + "/" + bucketName + "/" + normalizedPath;
    }

    /**
     * 内部使用：按 recordId 批量获取对象 URL（非预签名）
     */
    public Map<Long, String> batchGetObjectUrlByRecordIds(List<Long> recordIds) {
        if (recordIds == null || recordIds.isEmpty()) return Collections.emptyMap();
        List<Long> validIds = recordIds.stream().filter(id -> id != null && id > 0).distinct().toList();
        if (validIds.isEmpty()) return Collections.emptyMap();
        List<SysFileRecord> records = fileRecordService.listByIds(validIds);
        if (records == null || records.isEmpty()) return Collections.emptyMap();
        return records.stream()
                .filter(record -> record.getId() != null)
                .collect(Collectors.toMap(
                        SysFileRecord::getId,
                        record -> getDownloadUrl(record.getFilePath()),
                        (left, right) -> left
                ));
    }


    /**
     * 确保存储桶存在（可选）
     */
    private void createBucketIfNotExists() {
        try {
            s3Client.headBucket(b -> b.bucket(bucketName));
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                s3Client.createBucket(b -> b.bucket(bucketName));
            } else {
                throw e;
            }
        }
    }

    // 生成objectKey
    public String generateObjectKey(BizModule bizModule, Boolean userPrivate, String filename) {
        String extension = getExtension(filename);
        long timestamp = System.currentTimeMillis();
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String userId = userPrivate ? UserContext.getCurrentUser().getId().toString() : "public";
        return String.format("%s/%s/%d_%s%s", bizModule.getValue(), userId, timestamp, uuid, extension);
    }

    private String getExtension(String filename) {
        if (filename == null || filename.isEmpty()) {
            return "";
        }
        int dotIndex = filename.lastIndexOf('.');
        // 如果存在点且不是第一个字符（避免隐藏文件如 .gitignore 被误处理）
        if (dotIndex > 0 && dotIndex < filename.length() - 1) {
            return filename.substring(dotIndex);
        }
        return "";
    }

    public static String getExtensionFromKey(String key) {
        if (key == null || key.isEmpty()) return null;
        int lastDot = key.lastIndexOf('.');
        if (lastDot >= 0 && lastDot < key.length() - 1) {
            return key.substring(lastDot + 1).toLowerCase();
        }
        return null;
    }
}
