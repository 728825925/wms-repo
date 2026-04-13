package com.yueshu.core.system.domain.dto;

import com.yueshu.core.system.enumclass.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysUserAddDto {
    private Long deptId;

    private String username;

    private String phone;

    private String email;

    private String realName;

    private String password;

    private String nickName;

    private UserStatus userStatus;
}
