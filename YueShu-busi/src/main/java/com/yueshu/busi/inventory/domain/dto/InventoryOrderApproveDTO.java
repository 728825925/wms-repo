package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InventoryOrderApproveDTO {
    @NotNull
    private Long orderId;
    @NotNull
    private Boolean approved;
    private String remark;
}

