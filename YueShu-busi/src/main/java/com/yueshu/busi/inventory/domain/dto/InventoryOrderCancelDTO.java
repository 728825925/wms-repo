package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryOrderCancelDTO {
    @NotNull
    private Long orderId;
    private String remark;
}

