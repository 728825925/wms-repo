package com.yueshu.core.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysDeptUpdateDTO {

    private Long id;

    @NotBlank(message = "部门名称不能为空")
    private String deptName;

    private Integer seq;

}
