package com.yueshu.core.system.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysUserEditDTO {
    private Long id;

    private String phone;

    private String email;

    private String account;

    private String realName;

    private String password;

    private String nickName;

    private List<Long> roleId;
}
