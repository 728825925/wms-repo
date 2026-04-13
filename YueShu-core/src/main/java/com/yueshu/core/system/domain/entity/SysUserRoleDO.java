package com.yueshu.core.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * @author yuetao
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_user_role")
@Accessors(chain = true)
@Builder
public class SysUserRoleDO extends BaseDO<SysUserRoleDO> {
    @TableField("user_id")
    @Meta(label = "用户ID")
    private Long userId;

    @TableField("role_id")
    @Meta(label = "角色ID")
    private Long roleId;
}
