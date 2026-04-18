package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InventoryOrderExchangeItemCreateDTO {
    @NotNull
    private Long skuId;

    @NotNull
    private Long locationId;

    /** 用户输入的变化量：正数（系统会根据子单方向自动转换为入库/出库正负号） */
    @NotNull
    private Integer changeQty;

    /** 出库子单的批次号（可选；为空时系统会自动推荐/生成） */
    private String batchCode;

    /** 业务单价（换货入库可视为入库成本；换货出库可视为销售价） */
    private BigDecimal unitPrice;

    /** 单位成本（可选；出库未传时将按批次成本/sku成本价自动结转） */
    private BigDecimal unitCost;
}

