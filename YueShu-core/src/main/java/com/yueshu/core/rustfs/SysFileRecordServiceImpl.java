package com.yueshu.core.rustfs;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.rustfs.dto.RustFsEvent;
import com.yueshu.core.rustfs.mapper.SysFileRecordMapper;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SysFileRecordServiceImpl extends BaseServiceImpl<SysFileRecordMapper, SysFileRecord> implements SysFileRecordService {
    @Value("${rustfs.webhook.token}")
    private String webhookToken;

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
    public void afterUploadHook(RustFsEvent event, String token) {
        if (!("Bearer " + webhookToken).equals(token)) {
            return;
        }
        String key = event.getFirstRecord().s3.object.getDecodedKey();
        SysFileRecord record = fileRecordMapper.selectOne(new LambdaQueryWrapper<SysFileRecord>().eq(SysFileRecord::getFilePath, key));
        record.setUploadStatus(true);
        fileRecordMapper.updateById(record);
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
