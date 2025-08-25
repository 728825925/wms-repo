package com.yueshu.core.system.service;

import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.domain.dto.DictItemDTO;
import com.yueshu.core.system.domain.entity.DictItemDO;

import java.util.List;
import java.util.Map;

public interface DictItemService {
    PageResult<DictItemDO> listDictItem(PageQuery<DictItemDO> query);

    Map<String, List<DictItemDO>> listByTypeCodes(List<String> typeCode);

    void add(DictItemDTO item);

    void update(DictItemDTO item);

    void delete(List<Long> ids);
} 