package com.yueshu.busi.inventory.service;

import com.yueshu.busi.inventory.domain.entity.AttributeValue;
import com.yueshu.core.system.domain.base.BaseService;

import java.util.List;

public interface AttributeValueService extends BaseService<AttributeValue> {
    List<AttributeValue> listByAttrId(Long attrId);
}
