package com.yueshu.core.rustfs.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.core.common.Result;
import com.yueshu.core.rustfs.RustFSStorageService;
import com.yueshu.core.rustfs.SysFileRecord;
import com.yueshu.core.rustfs.SysFileRecordService;
import com.yueshu.core.rustfs.dto.PresignedUploadResponse;
import com.yueshu.core.rustfs.dto.UploadRequest;
import com.yueshu.core.rustfs.dto.UploadStatusConfirmRequest;
import com.yueshu.core.rustfs.dto.UploadVerifyRequest;
import com.yueshu.core.system.domain.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/rustfs")
@Tag(name = "文件管理", description = "文件相关操作")
public class SysFileRecordController extends BaseController<SysFileRecord, SysFileRecord, SysFileRecord> {
    @Override
    public String getPermissionPrefix() {
        return "";
    }

    @Autowired
    private SysFileRecordService sysFileRecordService;

    @Override
    public List<SFunction<SysFileRecord, ?>> uniqueField() {
        return List.of();
    }

    @Autowired
    private RustFSStorageService rustFsStorageService;

    @PostMapping(value = "/upload-url")
    @Operation(summary = "获取上传文件的链接（公开目录含 putCacheControl，PUT 须带同名头）")
    public Result<PresignedUploadResponse> getPresignedUploadUrl(@RequestBody UploadRequest uploadRequest) {
        return Result.success(rustFsStorageService.getPresignedUploadUrl(uploadRequest));
    }

    @GetMapping("/download-url")
    @Operation(summary = "生成带过期时间的下载链接")
    public Result<String> getDownloadUrl(@RequestParam("filePath") String filePath) {
        return Result.success(rustFsStorageService.getDownloadUrl(filePath));
    }

    @GetMapping("/preview-url")
    @Operation(summary = "生成带过期时间的预览链接")
    public Result<String> getPreview(@RequestParam("filePath") String filePath) {
        return Result.success(rustFsStorageService.getPreviewUrl(filePath));
    }

    @GetMapping("/preview-url-batch")
    @Operation(summary = "按文件记录ID批量生成预览链接")
    public Result<java.util.Map<Long, String>> getPreviewBatch(@RequestParam("recordIds") List<Long> recordIds) {
        return Result.success(rustFsStorageService.batchGetPreviewUrlByRecordIds(recordIds));
    }

    @GetMapping("/list-by-biz")
    @Operation(summary = "按业务模块和业务ID查询文件")
    public Result<List<SysFileRecord>> listByBiz(@RequestParam("bizModule") com.yueshu.core.rustfs.BizModule bizModule,
                                                 @RequestParam("bizId") Long bizId) {
        return Result.success(sysFileRecordService.listByBiz(bizModule, bizId));
    }

    @GetMapping("/record-by-path")
    @Operation(summary = "按文件路径查询上传记录")
    public Result<SysFileRecord> getRecordByPath(@RequestParam("filePath") String filePath) {
        return Result.success(sysFileRecordService.getByFilePath(filePath));
    }

    @PostMapping(value = "/verify-uploaded")
    @Operation(summary = "兜底校验文件是否已上传到桶")
    public Result<Boolean> verifyUploaded(@Valid @RequestBody UploadVerifyRequest request) {
        return Result.success(rustFsStorageService.existsObject(request.getFilePath()));
    }

    @PostMapping(value = "/confirm-upload-status")
    @Operation(summary = "按记录ID回填上传状态（调用方自行确认对象已上传后调用）")
    public Result<Void> confirmUploadStatus(@Valid @RequestBody UploadStatusConfirmRequest request) {
        sysFileRecordService.confirmUploadStatus(request.getRecordId(), request.getUploadStatus());
        return Result.success();
    }

}
