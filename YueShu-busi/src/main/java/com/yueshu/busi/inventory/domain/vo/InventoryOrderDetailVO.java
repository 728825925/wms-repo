package com.yueshu.busi.inventory.domain.vo;

import com.yueshu.busi.inventory.domain.entity.InventoryOrderDO;
import lombok.Data;

import java.util.List;

@Data
public class InventoryOrderDetailVO {
    private InventoryOrderDO order;
    private List<InventoryOrderItemVO> items;
}

