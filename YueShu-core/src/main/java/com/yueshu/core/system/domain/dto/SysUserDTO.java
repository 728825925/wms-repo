package com.yueshu.core.system.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yueshu.core.system.enumclass.UserStatus;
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
    private Long deptId;

    @NotBlank(message = "账号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "账号必须以手机号格式")
    private String username;

    @JsonIgnore
    @NotBlank(message = "密码不能为空")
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

    @NotBlank(message = "状态不能为空")
    private UserStatus userStatus;

    private String avatar;
}
