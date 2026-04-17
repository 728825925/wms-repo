package com.yueshu.busi.inventory.service;

import com.yueshu.busi.inventory.domain.dto.InventoryOrderApproveDTO;
import com.yueshu.busi.inventory.domain.dto.InventoryOrderCreateDTO;
import com.yueshu.busi.inventory.domain.dto.InventoryOrderExchangeCreateDTO;
import com.yueshu.busi.inventory.domain.dto.InventoryOrderSubmitDTO;
import com.yueshu.busi.inventory.domain.entity.InventoryOrderDO;
import com.yueshu.busi.inventory.domain.vo.InventoryOrderDetailVO;
import com.yueshu.busi.inventory.domain.vo.InventoryOrderItemVO;
import com.yueshu.core.system.domain.base.BaseService;

import java.util.Map;
import java.util.List;

public interface InventoryOrderService extends BaseService<InventoryOrderDO> {
    Long createOrder(InventoryOrderCreateDTO dto);

    Map<String, Long> createExchange(InventoryOrderExchangeCreateDTO dto);

    InventoryOrderDetailVO detail(Long orderId);

    List<InventoryOrderItemVO> items(Long orderId);

    void submit(InventoryOrderSubmitDTO dto);

    void approve(InventoryOrderApproveDTO dto);

    void execute(Long orderId);

    void cancel(Long orderId, String remark);
}

