package com.yueshu.core.rustfs;

import com.yueshu.core.common.MimeTypeConstants;
import com.yueshu.core.context.UserContext;
import com.yueshu.core.rustfs.dto.UploadRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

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

    @Value("${kkfileview.base-url}")
    private String kkBaseUrl;

    @Value("${rustfs.upload-size}")
    private Integer maxFileSize;


    /**
     * 上传文件到 RustFS
     *
     * @return 文件的公开访问 URL（如果桶是公开的）或 objectKey
     */
    @Transactional(rollbackFor = Exception.class)
    public String getPresignedUploadUrl(UploadRequest uploadRequest) {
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

        // 4. 构建 S3 PutObjectRequest
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(filePath)
                .contentType(uploadRequest.getContentType())
                .contentLength(uploadRequest.getFileSize())
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(expirationMinute))
                .putObjectRequest(putObjectRequest)
                .build();

        PresignedPutObjectRequest presignedPut = s3Presigner.presignPutObject(presignRequest);
        return presignedPut.url().toString();
    }

    /**
     * 生成临时下载链接
     *
     * @param filePath 文件的路径
     * @return 文件的输入流
     */
    public String getDownloadUrl(String filePath) {
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(filePath)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .getObjectRequest(getRequest)
                // 有效期 60 分钟
                .signatureDuration(Duration.ofMinutes(expirationMinute))
                .build();

        PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);

        return presignedRequest.url().toString();
    }

    /**
     * KKFILEVIEW 预览
     * 前端直接 iframe 嵌入这个 URL 即可
     */
    public String getPreviewUrl(String filePath) {
        // 1. 获取 RustFS 的可访问链接 (带签名或公网链接)
        String fileUrl = getDownloadUrl(filePath);
        String base64Url = Base64.getEncoder().encodeToString(fileUrl.getBytes(StandardCharsets.UTF_8));
        // 3. 对 Base64 字符串进行 URL 编码（防止特殊字符破坏参数）
        String encodedBase64Url = URLEncoder.encode(base64Url, StandardCharsets.UTF_8);
        // 4. 拼接最终的预览地址
        return kkBaseUrl + encodedBase64Url;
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
