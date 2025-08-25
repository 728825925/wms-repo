package com.yueshu.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_role_menu")
@Accessors(chain = true)
@Builder
public class SysRoleMenuDO extends BaseDO<SysRoleMenuDO> {
    @TableField("role_id")
    private Long roleId;

    @TableField("menu_id")
    private Long menuId;
}
