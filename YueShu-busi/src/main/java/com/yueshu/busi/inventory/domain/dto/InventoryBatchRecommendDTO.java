package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryBatchRecommendDTO {
    @NotNull
    private Long skuId;
    @NotNull
    private Long warehouseId;
    @NotNull
    private Long locationId;
    /** 出库数量（正数） */
    @NotNull
    private Integer requiredQty;
    /** 批次策略：FIFO / FEFO */
    @NotBlank
    private String strategy;
}

