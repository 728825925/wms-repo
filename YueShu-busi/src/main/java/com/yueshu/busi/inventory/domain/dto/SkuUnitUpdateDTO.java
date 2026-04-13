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
public class SkuUnitUpdateDTO {
    @NotNull
    private Long id;
    @NotNull
    private Long skuId;
    @NotBlank
    private String unitName;
    @NotNull
    private Boolean isBase;
    @NotNull
    private BigDecimal convertRate;
}
