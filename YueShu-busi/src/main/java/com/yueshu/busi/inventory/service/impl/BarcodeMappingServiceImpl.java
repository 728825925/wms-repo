package com.yueshu.busi.inventory.service.impl;

import com.yueshu.busi.inventory.domain.entity.BarcodeMappingDO;
import com.yueshu.busi.inventory.mapper.BarcodeMappingMapper;
import com.yueshu.busi.inventory.service.BarcodeMappingService;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class BarcodeMappingServiceImpl extends BaseServiceImpl<BarcodeMappingMapper, BarcodeMappingDO> implements BarcodeMappingService {
}

