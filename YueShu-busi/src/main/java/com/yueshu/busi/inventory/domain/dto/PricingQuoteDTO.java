package com.yueshu.busi.inventory.domain.dto;

import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.inventory.enumclass.InventoryOrderType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PricingQuoteDTO {
    @NotNull
    private Long skuId;
    private Long customerId;
    private SettlementType settlementType;
    @NotNull
    private InventoryOrderType orderType;
    private Integer qty;
    private LocalDateTime bizDate;
}

