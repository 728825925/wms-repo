package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttributeUpdateDTO {
    @NotNull
    private Long id;
    @NotBlank
    private String attrName;
    private Boolean requiredFlag;
    private Integer sortNo;
}
