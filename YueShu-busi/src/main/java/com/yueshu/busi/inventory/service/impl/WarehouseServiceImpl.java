package com.yueshu.busi.inventory.service.impl;

import com.yueshu.busi.inventory.domain.entity.WarehouseDO;
import com.yueshu.busi.inventory.mapper.WarehouseMapper;
import com.yueshu.busi.inventory.service.WarehouseService;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class WarehouseServiceImpl extends BaseServiceImpl<WarehouseMapper, WarehouseDO> implements WarehouseService {
}

