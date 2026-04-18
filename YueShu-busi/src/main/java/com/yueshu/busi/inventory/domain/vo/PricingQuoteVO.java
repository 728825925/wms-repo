package com.yueshu.busi.inventory.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PricingQuoteVO {
    private BigDecimal unitPrice;
    private BigDecimal unitCost;
    private BigDecimal amount;
    private String priceSource;
    private Long matchedRuleId;
    private BigDecimal bottomLinePrice;
    private Boolean bottomLineViolated;
    private BigDecimal lastDealPrice;
    private BigDecimal historyLowestPrice;
}

