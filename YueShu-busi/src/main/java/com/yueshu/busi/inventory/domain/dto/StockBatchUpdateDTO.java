package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockBatchUpdateDTO {
    @NotNull
    private Long id;
    @NotNull
    private Long skuId;
    @NotBlank
    private String batchNo;
    @NotNull
    private Integer quantity;
    private LocalDate productionDate;
    private LocalDate expiryDate;
}
