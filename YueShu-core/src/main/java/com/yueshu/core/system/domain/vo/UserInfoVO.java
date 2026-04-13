package com.yueshu.core.system.domain.vo;

import com.yueshu.core.system.domain.dto.SysUserDTO;
import com.yueshu.core.system.enumclass.UserStatus;
import lombok.Builder;
import lombok.Setter;

import java.util.List;

@Setter
@Builder
public class UserInfoVO {
    private String token;
    private String tenantName;
    private SysUserDTO userInfo;
    private List<String> perms;
    private List<String> roles;

    public String getToken() {
        return token;
    }
    public List<String> getRoles() {
        return roles;
    }
    public List<String> getPerms() {
        return perms;
    }

    public String getTenantName() {
        return tenantName;
    }

    public String getAvatar() {
        return userInfo.getAvatar();
    }

    public UserStatus getUserStatus() {
        return userInfo.getUserStatus();
    }

    public String getNickName() {
        return userInfo.getNickName();
    }

    public String getRealName() {
        return userInfo.getRealName();
    }

    public String getEmail() {
        return userInfo.getEmail();
    }

    public String getPhone() {
        return userInfo.getPhone();
    }

    public String getUsername() {
        return userInfo.getUsername();
    }

    public Long getDeptId() {
        return userInfo.getDeptId();
    }
}
