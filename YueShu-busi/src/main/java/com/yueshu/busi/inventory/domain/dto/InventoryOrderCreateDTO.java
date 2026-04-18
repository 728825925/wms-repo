package com.yueshu.busi.inventory.domain.dto;

import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.inventory.enumclass.InventoryOrderType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class InventoryOrderCreateDTO {
    @NotNull
    private InventoryOrderType orderType;
    @NotNull
    private Long warehouseId;
    /** 客户ID（例如销售出库、换货场景必填） */
    private Long customerId;
    /** 结算方式（现结/月结） */
    private SettlementType settlementType;
    private String bizNo;
    private String remark;
    @Valid
    @NotEmpty
    private List<InventoryOrderItemCreateDTO> items;
}

