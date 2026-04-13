package com.yueshu.busi.inventory.domain.dto;

import com.yueshu.busi.inventory.enumclass.AttrType;
import com.yueshu.busi.inventory.enumclass.AttrUse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttributeCreateDTO {
    @NotNull
    private AttrUse attrUse;
    @NotBlank
    private String attrName;
    @NotNull
    private AttrType inputType;
    private Boolean requiredFlag;
    private Integer sortNo;
}
