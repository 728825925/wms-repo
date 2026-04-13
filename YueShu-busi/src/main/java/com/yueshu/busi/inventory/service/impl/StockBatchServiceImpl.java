package com.yueshu.busi.inventory.service.impl;

import com.yueshu.busi.inventory.domain.entity.StockBatchDO;
import com.yueshu.busi.inventory.mapper.StockBatchMapper;
import com.yueshu.busi.inventory.service.StockBatchService;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class StockBatchServiceImpl extends BaseServiceImpl<StockBatchMapper, StockBatchDO> implements StockBatchService {
}
