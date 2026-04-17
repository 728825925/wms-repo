package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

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
}

