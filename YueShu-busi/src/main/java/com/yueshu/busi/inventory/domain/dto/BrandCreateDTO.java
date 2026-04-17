package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BrandCreateDTO {
    @NotBlank
    private String name;
//    private String logo;
//    @NotBlank
//    private String brandCode;
}
