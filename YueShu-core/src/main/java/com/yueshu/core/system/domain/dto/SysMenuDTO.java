package com.yueshu.core.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysMenuDTO {
    private Long id;
    private Long parentId;

    @NotBlank(message = "标题不能为空")
    private String title;

    @NotBlank(message = "菜单名称不能为空")
    private String name;


    @NotBlank(message = "路由路径不能为空")
    private String path;

//    @NotBlank(message = "组件路径不能为空")
    private String component;

    private String perms;

    @NotBlank(message = "图标不能为空")
    private String icon;
}
