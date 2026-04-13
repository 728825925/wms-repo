package com.yueshu.busi.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.busi.inventory.domain.entity.AttributeValue;
import com.yueshu.busi.inventory.mapper.AttributeValueMapper;
import com.yueshu.busi.inventory.service.AttributeValueService;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttributeValueServiceImpl extends BaseServiceImpl<AttributeValueMapper, AttributeValue> implements AttributeValueService {
    @Override
    public List<AttributeValue> listByAttrId(Long attrId) {
        return this.list(new LambdaQueryWrapper<AttributeValue>()
                .eq(AttributeValue::getAttrId, attrId)
                .orderByAsc(AttributeValue::getSortNo));
    }
}
