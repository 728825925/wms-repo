package com.yueshu.busi.inventory.domain.dto;

import com.yueshu.busi.customer.enumclass.CustomerLevel;
import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.inventory.enumclass.PriceCalcType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PriceRuleItemUpdateDTO {
    @NotNull
    private Long id;
    @NotNull
    private Long ruleId;
    @NotNull
    private Long skuId;
    private Long customerId;
    private CustomerLevel customerLevel;
    private SettlementType settlementType;
    private PriceCalcType calcType;
    @NotNull
    private BigDecimal priceValue;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private Boolean enabled;
}

