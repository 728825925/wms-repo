package com.yueshu.core.rustfs;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.rustfs.mapper.SysFileRecordMapper;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class SysFileRecordServiceImpl extends BaseServiceImpl<SysFileRecordMapper, SysFileRecord> implements SysFileRecordService {

    @Autowired
    private SysFileRecordMapper fileRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysFileRecord saveRecord(SysFileRecord sysFileRecord) {
        fileRecordMapper.insert(sysFileRecord);
        return sysFileRecord;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmUploadStatus(Long recordId, Boolean uploadStatus) {
        if (recordId == null || recordId <= 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "recordId 无效");
        }
        SysFileRecord record = fileRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件记录不存在: " + recordId);
        }
        boolean status = uploadStatus != null ? uploadStatus : true;
        record.setUploadStatus(status);
        fileRecordMapper.updateById(record);
        log.info("文件上传状态已回填，recordId={}, uploadStatus={}", recordId, status);
    }

    @Override
    public List<SysFileRecord> listByBiz(BizModule bizModule, Long bizId) {
        return fileRecordMapper.selectList(new LambdaQueryWrapper<SysFileRecord>()
                .eq(SysFileRecord::getBizModule, bizModule)
                .eq(SysFileRecord::getBizId, bizId)
                .eq(SysFileRecord::getUploadStatus, true)
                .orderByDesc(SysFileRecord::getCreateTime));
    }

    @Override
    public SysFileRecord getByFilePath(String filePath) {
        return fileRecordMapper.selectOne(
                new LambdaQueryWrapper<SysFileRecord>().eq(SysFileRecord::getFilePath, filePath)
        );
    }

    @Override
    public SysFileRecord getById(Long id) {
        return fileRecordMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        fileRecordMapper.deleteById(id);
    }

    @Override
    public List<SysFileRecord> listByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return fileRecordMapper.selectBatchIds(ids);
    }
}
