package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InventoryOrderItemCreateDTO {
    @NotNull
    private Long skuId;
    @NotNull
    private Long locationId;
    /** 变化量：正数入库，负数出库 */
    @NotNull
    private Integer changeQty;
    private String batchCode;

    /** 业务单价（采购价/销售价等；为空时系统会按 SKU 默认值/策略自动填充） */
    private BigDecimal unitPrice;

    /** 单位成本（为空时系统会按 SKU/批次默认值自动填充；出库通常从批次成本结转） */
    private BigDecimal unitCost;
}

