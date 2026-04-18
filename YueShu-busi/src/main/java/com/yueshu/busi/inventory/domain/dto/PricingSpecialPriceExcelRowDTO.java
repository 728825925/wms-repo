package com.yueshu.busi.inventory.domain.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PricingSpecialPriceExcelRowDTO {
    @ExcelProperty("客户名称")
    private String customerName;

    @ExcelProperty("结算方式")
    private String settlementType;

    @ExcelProperty("SKU编码")
    private String skuCode;

    @ExcelProperty("价格")
    private BigDecimal priceValue;
}

