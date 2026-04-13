package com.yueshu.core.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import com.yueshu.core.system.enumclass.MenuScope;
import com.yueshu.core.system.enumclass.MenuType;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * @author yuetao
 * 菜单配置
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_menu")
@Accessors(chain = true)
@Builder
public class SysMenuDO extends BaseDO<SysMenuDO> {
    @Meta(label = "菜单作用域", dictCode = "menu_scope", isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true, visible = true)
    private MenuScope menuScope = MenuScope.TENANT;

    @TableField("title")
    @Meta(label = "标题", isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true, visible = true)
    private String title;

    @TableField("menu_type")
    @Meta(label = "菜单类型", dictCode = "menu_type", isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true, visible = true)
    private MenuType menuType;

    @TableField("parent_id")
    @Meta(label = "父菜单ID", isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long parentId;

    @TableField("path")
    @Meta(label = "路由路径", isAddForm = true, addRequired = true, isEditForm = true, editRequired = true, visible = true)
    private String path;

    @TableField("perms")
    @Meta(label = "权限标识", isAddForm = true, addRequired = true, isEditForm = true, editRequired = true, visible = true)
    private String perms;

    @TableField(value = "\"order\"")
    @Meta(label = "排序")
    private Integer order;

}
