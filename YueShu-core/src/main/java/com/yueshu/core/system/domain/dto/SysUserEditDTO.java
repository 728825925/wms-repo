package com.yueshu.core.system.domain.dto;

import com.yueshu.core.system.enumclass.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysUserEditDTO {
    private Long id;

    private String phone;

    private String email;

    private String realName;

    private UserStatus userStatus;
}
