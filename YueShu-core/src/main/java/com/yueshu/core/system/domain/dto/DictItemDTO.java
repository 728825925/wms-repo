package com.yueshu.core.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DictItemDTO {
    private Long id;
//    @NotNull(message = "字典类型ID不能为空")
    private Long typeId;

    @NotBlank(message = "字典项编码不能为空")
    @Size(max = 64, message = "字典项编码不能超过64个字符")
    private String itemCode;

    @NotBlank(message = "字典项名称不能为空")
    @Size(max = 128, message = "字典项名称不能超过128个字符")
    private String itemName;

    @NotBlank(message = "字典项值不能为空")
    @Size(max = 128, message = "字典项值不能超过128个字符")
    private String itemValue;

    private Integer sort;
}
