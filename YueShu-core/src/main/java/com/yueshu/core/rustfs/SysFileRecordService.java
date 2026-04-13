package com.yueshu.core.rustfs;

import com.yueshu.core.rustfs.dto.RustFsEvent;

import java.util.List;

public interface SysFileRecordService {
    SysFileRecord saveRecord(SysFileRecord sysFileRecord);

    void afterUploadHook(RustFsEvent event, String token);

    List<SysFileRecord> listByBiz(BizModule bizModule, Long bizId);

    SysFileRecord getByFilePath(String filePath);

    SysFileRecord getById(Long id);

    void deleteById(Long id);

    List<SysFileRecord> listByIds(List<Long> ids);
}
