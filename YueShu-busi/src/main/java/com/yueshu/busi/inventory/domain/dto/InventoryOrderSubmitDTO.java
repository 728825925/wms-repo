package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryOrderSubmitDTO {
    @NotNull
    private Long orderId;
}

