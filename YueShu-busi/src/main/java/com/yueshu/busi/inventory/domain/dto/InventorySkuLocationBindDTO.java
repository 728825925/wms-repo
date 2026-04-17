package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventorySkuLocationBindDTO {
    /** SKU ID */
    @NotNull
    private Long skuId;
    /** 仓库 ID */
    @NotNull
    private Long warehouseId;
    /** 库位 ID */
    @NotNull
    private Long locationId;
    /** 默认批次号（可选） */
    private String batchCode;
}

