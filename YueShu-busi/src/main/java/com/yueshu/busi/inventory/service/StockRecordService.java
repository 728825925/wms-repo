package com.yueshu.busi.inventory.service;


import com.yueshu.busi.inventory.domain.entity.StockRecordDO;
import com.yueshu.busi.inventory.domain.vo.StockRecordOrderVO;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.domain.base.BaseService;

import java.util.List;

public interface StockRecordService extends BaseService<StockRecordDO> {
    List<StockRecordOrderVO> listByOrderId(Long orderId);

    PageResult<StockRecordOrderVO> pageReadable(PageQuery<StockRecordDO> query);
}
