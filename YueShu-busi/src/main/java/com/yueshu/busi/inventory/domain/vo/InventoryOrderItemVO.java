package com.yueshu.busi.inventory.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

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

    private BigDecimal unitPrice;
    private BigDecimal amount;
    private BigDecimal unitCost;
    private BigDecimal costAmount;
}

