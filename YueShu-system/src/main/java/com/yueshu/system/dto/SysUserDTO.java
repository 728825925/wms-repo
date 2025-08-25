package com.yueshu.system.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yueshu.system.entity.SysUserDO;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SysUserDTO {
    @TableField("dept_id") // 实际存储的加密密码
    private Long deptId;

    @NotBlank(message = "账号不能为空")
    @Size(min = 6, max = 20, message = "账号长度必须在6-20个字符之间")
    private String account;

    @JsonIgnore
    @NotBlank(message = "密码不能为空", groups = {SysUserDO.CreateGroup.class})
    private String password;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email(message = "邮箱格式不正确")
    private String email;

    @Size(min = 2, max = 10, message = "真实姓名长度必须在2-10个字符之间")
    private String realName;

    @Size(max = 20, message = "昵称长度不能超过20个字符")
    private String nickName;

    private Integer lockFlag = 0; // 默认未锁定

    private String avatar;

}
