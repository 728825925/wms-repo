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
public class SkuStockUpdateDTO {
    @NotNull
    private Long id;
    @NotNull
    private Long productId;
    @NotBlank
    private String skuCode;
    private String barCode;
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
