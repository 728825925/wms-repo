package com.yueshu.busi.inventory.domain.dto;

import com.yueshu.busi.customer.enumclass.CustomerLevel;
import com.yueshu.busi.customer.enumclass.SettlementType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PricingRuleItemSaveDTO {
    private Long id;
    @NotNull
    private Long skuId;
    private Long customerId;
    private CustomerLevel customerLevel;
    private SettlementType settlementType;
    @NotNull
    private BigDecimal priceValue;
}

