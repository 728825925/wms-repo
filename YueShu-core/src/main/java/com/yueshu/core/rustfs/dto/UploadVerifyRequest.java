package com.yueshu.core.rustfs.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadVerifyRequest {
    @NotBlank(message = "filePath 不能为空")
    private String filePath;

    private String bizModule;
    private Long bizId;
    private String fileName;
    private Long fileSize;
}
