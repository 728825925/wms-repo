package com.yueshu.core.config;

import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StpInterfaceConfig implements StpInterface {

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
         return (List<String>) StpUtil.getSession().get("permissions");
    }


    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return (List<String>) StpUtil.getSession().get("roleCodeList");
    }
}
