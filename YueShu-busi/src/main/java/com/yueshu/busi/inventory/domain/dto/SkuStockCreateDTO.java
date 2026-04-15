package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkuStockCreateDTO {
    @NotNull
    private Long productId;
    @NotBlank
    private String skuCode;
    private String specs;
    @NotNull
    private Integer stockQuantity;
    @NotNull
    private BigDecimal salePrice;
    @NotNull
    private BigDecimal costPrice;
    @NotBlank
    private String baseUnit;
    private Long mainFileRecordId;
}
