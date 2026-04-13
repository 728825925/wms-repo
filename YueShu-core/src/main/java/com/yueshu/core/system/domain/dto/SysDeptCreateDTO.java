package com.yueshu.core.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SysDeptCreateDTO {

    private Long parentId;

    private String parentDeptCode;

    @NotBlank(message = "部门名称不能为空")
    private String deptName;

    private String deptCode;

    private Integer seq;

    private Integer level;

    private Long rootId;
}
