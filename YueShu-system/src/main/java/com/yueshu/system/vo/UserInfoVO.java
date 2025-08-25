package com.yueshu.system.vo;

import com.yueshu.system.dto.SysUserDTO;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserInfoVO {
    private String token;
    private SysUserDTO userInfo;
    private List<String> permissions;
    private List<Long> roles;

}
