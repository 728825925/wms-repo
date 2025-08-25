package com.yueshu.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.system.annotation.Meta;
import com.yueshu.system.constant.BaseEnum;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_menu")
@Accessors(chain = true)
@Builder
public class SysMenuDO extends BaseDO<SysMenuDO> {
    public enum MenuType implements BaseEnum {
        M("M", "目录"),
        C("C", "菜单"),
        F("F", "按钮"),
        S("S", "常量页面");
        private final String value;
        private final String label;

        MenuType(String value, String label) {
            this.value = value;
            this.label = label;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String getLabel() {
            return label;
        }
    }

    @TableField("parent_id")
    @Meta(label = "父菜单ID")
    private Long parentId;

    @NotBlank(message = "菜单标题不能为空")
    @TableField("title")
    @Meta(label = "菜单标题",isAddForm = true,isEditForm = true,addRequired = true,editRequired = true,visible = true)
    private String title;

    @NotBlank(message = "菜单名称不能为空")
    @TableField("name")
    @Meta(label = "菜单名称",isAddForm = true,isEditForm = true,addRequired = true,editRequired = true,visible = true)
    private String name;

    @TableField("menu_type")
    @Meta(label = "菜单类型",dictCode = "menu_type")
    private MenuType menuType;

    @TableField("path")
    @Meta(label = "路由路径",isAddForm = true,isEditForm = true,addRequired = true,editRequired = true,visible = true)
    private String path;

    @TableField("component")
    @Meta(label = "组件路径",isAddForm = true,isEditForm = true,addRequired = true,editRequired = true,visible = true)
    private String component;

    @TableField("perms")
    @Meta(label = "权限标识",isAddForm = true,isEditForm = true,visible = true)
    private String perms;

    @TableField("icon")
    @Meta(label = "图标",isAddForm = true,isEditForm = true,addRequired = true,editRequired = true,visible = true)
    private String icon;

    @TableField(value = "\"order\"")
    @Meta(label = "排序")
    private Integer order;

    @TableField("visible")
    @Meta(label = "可见性",dictCode = "visible",isAddForm = true,isEditForm = true,addRequired = true,editRequired = true,visible = true)
    private Integer visible = 0;

    @TableField("status")
    @Meta(label = "状态")
    private Integer status = 0;

    @TableField(exist = false)
    private Boolean hasPerm;

    public SysMenuDO(Long parentId, String title, String name, MenuType menuType, String path, String component, String perms, String icon, Integer order, Integer visible, Integer status) {
        this.parentId = parentId;
        this.title = title;
        this.name = name;
        this.menuType = menuType;
        this.path = path;
        this.component = component;
        this.perms = perms;
        this.icon = icon;
        this.order = order;
        this.visible = visible;
        this.status = status;
    }

    // 创建时规则
    public interface CreateGroup {
    }

    // 更新时规则
    public interface UpdateGroup {
    }
}
