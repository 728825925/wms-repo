package com.yueshu.core.system.domain.dto;

import com.yueshu.core.system.enumclass.MenuScope;
import com.yueshu.core.system.enumclass.MenuType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysMenuDTO {
    private Long id;

    private Long parentId;

    @NotBlank(message = "菜单标题不能为空")
    private String title;

    @NotNull(message = "菜单范围不能为空")
    private MenuScope menuScope;

    @NotNull(message = "菜单类型不能为空")
    private MenuType menuType;

    @NotBlank(message = "路由路径不能为空")
    private String path;

    private String perms;
}
