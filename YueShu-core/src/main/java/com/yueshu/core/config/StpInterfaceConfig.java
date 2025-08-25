package com.yueshu.core.config;

import cn.dev33.satoken.stp.StpInterface;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.system.mapper.SysUserRoleMapper;
import com.yueshu.system.entity.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class StpInterfaceConfig implements StpInterface {
    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        List<String> permissions = new ArrayList<>();
        Long userId = Long.parseLong(loginId.toString());

        // 1. 获取用户所有角色ID
        List<Long> roleIds = new SysUserRoleDO().selectList(new LambdaQueryWrapper<SysUserRoleDO>()
                        .eq(SysUserRoleDO::getUserId, userId))
                .stream()
                .map(SysUserRoleDO::getRoleId)
                .collect(Collectors.toList());

        if (roleIds.isEmpty()) {
            return permissions;
        }

        // 2. 通过角色菜单关联表获取菜单ID
        List<Long> menuIds = new SysRoleMenuDO()
                .selectList(new LambdaQueryWrapper<SysRoleMenuDO>()
                        .in(SysRoleMenuDO::getRoleId, roleIds))
                .stream()
                .map(SysRoleMenuDO::getMenuId)
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(menuIds)) {
            return permissions;
        }

        // 3. 获取菜单权限标识
        new SysMenuDO()
                .selectList(new LambdaQueryWrapper<SysMenuDO>()
                        .in(SysMenuDO::getId, menuIds)
                        .isNotNull(SysMenuDO::getPerms))
                .stream()
                .map(SysMenuDO::getPerms)
                .filter(perm -> perm != null && !perm.trim().isEmpty())
                .map(String::trim)
                .forEach(permissions::add);

        return permissions;
    }


    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        Long userId = Long.parseLong(loginId.toString());
        return userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleDO>()
                        .eq(SysUserRoleDO::getUserId, userId))
                .stream()
                .map(item -> item.getRoleId().toString())
                .toList();
    }
}
