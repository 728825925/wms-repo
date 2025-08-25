package com.yueshu.system.entity;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.annotation.SqlCondition;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yueshu.system.annotation.Meta;
import com.yueshu.system.constant.RegexPatterns;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_user")
@Accessors(chain = true)
@Builder
public class SysUserDO extends BaseDO<SysUserDO> {

    @TableField("dept_id") // 实际存储的加密密码
    @Meta(label = "部门ID")
    private Long deptId;

    @TableField(value = "account", condition = SqlCondition.LIKE) // 指定字段映射和查询条件
    @Meta(
            label = "账号",
            visible = true,
            isSearchCondition = true,
            isAddForm = true,
            addRequired = true,
            regex = RegexPatterns.USERNAME,
            validFailMsg = RegexPatterns.USERNAME_VALID_FAIL_MSG
    )
    private String account;

    @JsonIgnore
    @TableField("password")
    @Meta(
            label = "密码",
            isAddForm = true,
            addRequired = true,
            isEditForm = true,
            editRequired = true,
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
            isEditForm = true
    )
    private String email;

    @TableField("real_name")
    @Meta(label = "真实姓名", visible = true, isAddForm = true)
    private String realName;

    @TableField("nick_name")
    @Meta(label = "昵称", visible = true, isAddForm = true)
    private String nickName;

    @TableField("lock_flag")
    @Meta(label = "用户状态", visible = true, dictCode = "user_status")
    private Integer lockFlag = 0; // 默认未锁定

    @TableField("avatar")
    @Meta(label = "头像", visible = true)
    private String avatar;

//    public String getPassword() {
//        return null;
//    }

    // 创建时规则
    public interface CreateGroup {
    }

    // 更新时规则
    public interface UpdateGroup {
    }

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
        return  BCrypt.checkpw(inputPassword, this.password);
    }



    public static void main(String[] args) {
        System.out.println(BCrypt.checkpw("yuetao1999", "$2a$10$th8jRCKBNHd4Sor01vgV0eOhMPH5Z18swHJQQazImtS3qF1KZazTy"));
    }
}