package com.yueshu.busi.inventory.domain.vo;

import lombok.Data;

@Data
public class InventoryOrderItemVO {
    private Long id;
    private Long orderId;
    private Long skuId;
    private String skuCode;
    private String productName;
    private Long locationId;
    private String locationCode;
    private String locationName;
    private Integer changeQty;
    private String batchCode;
}

