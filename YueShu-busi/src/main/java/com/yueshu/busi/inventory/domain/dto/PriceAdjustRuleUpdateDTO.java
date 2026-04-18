package com.yueshu.busi.inventory.domain.dto;

import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.inventory.enumclass.PriceAdjustType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PriceAdjustRuleUpdateDTO {
    @NotNull
    private Long id;
    @NotBlank
    private String ruleName;
    @NotNull
    private SettlementType settlementType;
    @NotNull
    private PriceAdjustType adjustType;
    @NotNull
    private BigDecimal adjustValue;
    private Boolean enabled;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
}

