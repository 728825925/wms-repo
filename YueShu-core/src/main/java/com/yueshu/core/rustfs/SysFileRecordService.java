package com.yueshu.core.rustfs;

import java.util.List;

public interface SysFileRecordService {
    SysFileRecord saveRecord(SysFileRecord sysFileRecord);

    /**
     * 调用方确认上传完成后回填记录状态（替代原 RustFS webhook）。
     */
    void confirmUploadStatus(Long recordId, Boolean uploadStatus);

    List<SysFileRecord> listByBiz(BizModule bizModule, Long bizId);

    SysFileRecord getByFilePath(String filePath);

    SysFileRecord getById(Long id);

    void deleteById(Long id);

    List<SysFileRecord> listByIds(List<Long> ids);
}
