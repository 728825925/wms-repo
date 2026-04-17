package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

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
}

