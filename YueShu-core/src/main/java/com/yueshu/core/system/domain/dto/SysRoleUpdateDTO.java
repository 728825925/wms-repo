package com.yueshu.core.system.domain.dto;

import com.yueshu.core.system.enumclass.DataScope;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysRoleUpdateDTO {

        private Long id;

        @NotBlank(message = "角色名称不能为空")
        private String roleName;


        @NotNull(message = "数据权限不能为空")
        private DataScope dataScope;

}
