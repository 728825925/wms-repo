package com.yueshu.core.rustfs.dto;

import com.yueshu.core.rustfs.BizModule;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadRequest {

    private BizModule bizModule = BizModule.COMMON;

    private Long bizId;

    private Boolean userPrivate = false;

    @NotBlank(message = "文件名不能为空")
    @Pattern(regexp = "^[^/\\\\:*?\"<>|]+$", message = "文件名包含非法字符") // 简单防止路径遍历
    private String fileName;

    @NotNull(message = "文件大小不能为空")
    @Min(value = 1, message = "文件大小必须大于 0")
    private Long fileSize;

    @NotBlank(message = "内容类型不能为空")
    private String contentType;
}
