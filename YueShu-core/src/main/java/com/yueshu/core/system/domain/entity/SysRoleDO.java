package com.yueshu.core.system.domain.entity;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import com.yueshu.core.system.enumclass.DataScope;
import com.yueshu.core.system.enumclass.RoleType;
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

    @NotBlank(message = "角色名称不能为空")
    @TableField("role_name")
    @Meta(label = "角色名称", isAddForm = true, isEditForm = true, addRequired = true, editRequired = true, visible = true)
    private String roleName;

    @NotBlank(message = "角色编码不能为空")
    @TableField("role_code")
    @Meta(label = "角色编码", isAddForm = true, addRequired = true, visible = true)
    private String roleCode;

    @TableField("role_sort")
    @Meta(label = "角色排序")
    private Integer roleSort = 0;

    @TableField("role_type")
    @Meta(label = "角色类型")
    private RoleType roleType;

    @TableField("data_scope")
    @Meta(label = "数据权限范围", dictCode = "data_scope", isAddForm = true, isEditForm = true, addRequired = true, editRequired = true, visible = true)
    private DataScope dataScope = DataScope.DEPT_ONLY;
}
