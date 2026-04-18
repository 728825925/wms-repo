package com.yueshu.busi.inventory.domain.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PricingSpecialPriceImportRowDTO {
    private String customerName;
    private String settlementType;
    private String skuCode;
    private BigDecimal priceValue;
}

