package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductUpdateDTO {
    @NotNull
    private Long id;
    @NotNull
    private Long categoryId;
    @NotNull
    private Long brandId;
    @NotBlank
    private String name;
    private String modelNo;
}
