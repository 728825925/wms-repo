package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttributeValueUpdateDTO {
    @NotNull
    private Long id;
    @NotBlank
    private String valueText;
    private String valueCode;
    private Integer sortNo;
}
