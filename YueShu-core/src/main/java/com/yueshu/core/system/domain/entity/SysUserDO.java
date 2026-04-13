package com.yueshu.core.system.domain.entity;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.constant.RegexPatterns;
import com.yueshu.core.system.domain.base.BaseDO;
import com.yueshu.core.system.enumclass.UserStatus;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * @author yuetao
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_user")
@Accessors(chain = true)
@Builder
public class SysUserDO extends BaseDO<SysUserDO> {

    @TableField(value = "username") // 指定字段映射和查询条件
    @Meta(
            label = "账号",
            visible = true,
            isSearchCondition = true,
            isAddForm = true,
            addRequired = true,
            regex = RegexPatterns.PHONE,
            validFailMsg = "请输入手机格式的账号名"
    )
    private String username;

    @JsonIgnore
    @TableField("password")
    @Meta(
            label = "密码",
            isAddForm = true,
            addRequired = true,
            regex = RegexPatterns.PASSWORD_MEDIUM,
            validFailMsg = RegexPatterns.PASSWORD_MEDIUM_VALID_FAIL_MSG
    )
    private String password;

    @TableField("phone")
    @Meta(
            label = "手机号",
            visible = true,
            isAddForm = true,
            addRequired = true,
            isEditForm = true,
            editRequired = true,
            regex = RegexPatterns.PHONE,
            validFailMsg = RegexPatterns.PHONE_VALID_FAIL_MSG
    )
    private String phone;

    @TableField("email")
    @Meta(
            label = "邮箱",
            visible = true,
            width = 200,
            isAddForm = true,
            isEditForm = true,
            addRequired = true,
            editRequired = true
    )
    private String email;

    @TableField("real_name")
    @Meta(label = "真实姓名", visible = true, isAddForm = true, isEditForm = true, addRequired = true, editRequired = true)
    private String realName;

    @TableField("nick_name")
    @Meta(label = "昵称", visible = true, isAddForm = true, addRequired = true)
    private String nickName;

    @TableField("bind_dept_id")
    @Meta(label = "绑定部门", isAddForm = true, isEditForm = true, addRequired = true, editRequired = true)
    private Long bindDeptId;


    @TableField("user_status")
    @Meta(label = "用户状态", visible = true, isAddForm = true, isSearchCondition = true, isEditForm = true, addRequired = true, editRequired = true,
            dictCode = "user_status")
    private UserStatus userStatus = UserStatus.ACTIVE;


    @TableField("avatar")
    @Meta(label = "头像", visible = true)
    private String avatar;

    /**
     * 密码加密处理
     */
    public void encryptPassword() {
        if (this.password != null) {
            this.password = BCrypt.hashpw(password);
        }
    }

    /**
     * 密码验证
     */
    public boolean passwordMatched(String inputPassword) {
        return BCrypt.checkpw(inputPassword, this.password);
    }

    public String getUserNameAndRealName() {
        return this.getRealName() + "|" + this.getUsername();
    }
}