package com.yueshu.core.system.service;

import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.domain.entity.DictTypeDO;

import java.util.List;

public interface DictTypeService {
    PageResult<DictTypeDO> listDictType(PageQuery<DictTypeDO> query);
    DictTypeDO getById(Long id);
    void add(DictTypeDO type);
    void update(DictTypeDO type);
    void delete(List<Long> id);
} 