package com.yueshu.core.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.domain.entity.DictItemDO;
import com.yueshu.core.system.domain.entity.DictTypeDO;
import com.yueshu.core.system.mapper.DictItemMapper;
import com.yueshu.core.system.mapper.DictTypeMapper;
import com.yueshu.core.system.service.DictTypeService;
import com.yueshu.core.util.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DictTypeServiceImpl implements DictTypeService {
    @Autowired
    private DictTypeMapper dictTypeMapper;
    @Autowired
    private DictItemMapper dictItemMapper;
    @Override
    public PageResult<DictTypeDO> listDictType(PageQuery<DictTypeDO> query) {
        return PageUtils.buildPage(query, dictTypeMapper::selectPage);
    }

    @Override
    public DictTypeDO getById(Long id) {
        return dictTypeMapper.selectById(id);
    }

    @Override
    public void add(DictTypeDO type) {
        dictTypeMapper.insert(type);
    }

    @Override
    public void update(DictTypeDO type) {
        dictTypeMapper.updateById(type);
    }

    @Override
    @Transactional
    public void delete(List<Long> id) {
        // 1. 先删除字典项（子表）
        dictItemMapper.delete(new LambdaQueryWrapper<DictItemDO>()
                .in(DictItemDO::getTypeId, id));

        // 2. 再删除字典类型（主表）
        dictTypeMapper.deleteByIds(id);
    }
} 