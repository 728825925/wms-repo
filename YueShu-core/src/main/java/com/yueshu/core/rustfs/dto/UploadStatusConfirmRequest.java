package com.yueshu.core.rustfs.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 调用方自行确认对象已上传后，回填 sys_file_record.upload_status。
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UploadStatusConfirmRequest {
    @NotNull(message = "recordId 不能为空")
    private Long recordId;

    /** 默认 true；如需标记失败可传 false */
    private Boolean uploadStatus;
}
