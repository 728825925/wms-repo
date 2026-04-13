package com.yueshu.busi.inventory.service.impl;

import com.yueshu.busi.inventory.domain.entity.StockRecordDO;
import com.yueshu.busi.inventory.mapper.StockRecordMapper;
import com.yueshu.busi.inventory.service.StockRecordService;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class StockRecordServiceImpl extends BaseServiceImpl<StockRecordMapper, StockRecordDO> implements StockRecordService {
}
