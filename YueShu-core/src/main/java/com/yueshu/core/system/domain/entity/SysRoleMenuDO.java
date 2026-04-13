package com.yueshu.core.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * @author yuetao
 *
 */
@EqualsAndHashCode(callSuper = true)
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
