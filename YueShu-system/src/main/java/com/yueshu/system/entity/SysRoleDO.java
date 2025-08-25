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
@TableName("sys_role")
@Accessors(chain = true)
@Builder
public class SysRoleDO extends BaseDO<SysRoleDO> {
    public enum DataScope implements BaseEnum {
        ALL("1", "全部数据权限"),
        DEPT_AND_CHILD("2", "本部门及以下数据权限"),
        DEPT("3", "本部门数据权限"),
        SELF("4", "仅本人数据权限");
        private final String value;
        private final String label;

        DataScope(String value, String label) {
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

    @NotBlank(message = "角色名称不能为空")
    @TableField("role_name")
    @Meta(label = "角色名称", isAddForm = true, isEditForm = true, addRequired = true, editRequired = true, visible = true)
    private String roleName;

    @NotBlank(message = "角色编码不能为空")
    @TableField("role_code")
    @Meta(label = "角色编码", isAddForm = true, isEditForm = true, addRequired = true, editRequired = true, visible = true)
    private String roleCode;

    @TableField("role_sort")
    @Meta(label = "角色排序")
    private Integer roleSort = 0;

    @TableField("data_scope")
    @Meta(label = "数据权限范围", dictCode = "data_scope", isAddForm = true, isEditForm = true, addRequired = true, editRequired = true, visible = true)
    private String dataScope = DataScope.DEPT_AND_CHILD.getValue();

    @TableField("status")
    @Meta(label = "状态")
    private Integer status = 1;

    // 创建时规则
    public interface CreateGroup {
    }

    // 更新时规则
    public interface UpdateGroup {
    }


}
