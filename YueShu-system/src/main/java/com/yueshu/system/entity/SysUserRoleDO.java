package com.yueshu.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.system.annotation.Meta;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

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
