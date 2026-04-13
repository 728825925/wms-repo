package com.yueshu.core.auth.processor;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.context.UserContext;
import com.yueshu.core.system.domain.entity.*;
import com.yueshu.core.system.enumclass.DataScope;
import com.yueshu.core.system.enumclass.MenuScope;
import com.yueshu.core.system.mapper.*;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Configuration
public class AfterLoginEventConfig {
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysDeptMapper deptMapper;
    @Autowired
    private TenantMapper tenantMapper;
    @Autowired
    private SysMenuMapper menuMapper;

    @Bean
    @Order(20)
    public AfterLoginEvent userDataScope() {
        return user -> {
            SaSession session = StpUtil.getSession();
            UserContext.LoginUser loginUser = new UserContext.LoginUser(user);
            MDC.put("userId", user.getUserNameAndRealName());
            // 设置数据权限
            List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleDO>().eq(SysUserRoleDO::getUserId, user.getId()))
                    .stream().map(SysUserRoleDO::getRoleId).toList();

            List<DataScope> list = roleMapper.selectBatchIds(roleIds).stream().map(SysRoleDO::getDataScope).toList();
            DataScope maxDataScope = DataScope.getMaxDataScope(list);
            TenantDO tenantDO = tenantMapper.selectById(user.getTenantId());
            Long deptId = user.getBindDeptId();
            String dataScopeCondition;
            switch (maxDataScope) {
                case DEPT_ALL -> {
                    dataScopeCondition = "1 = 1";
                }
                case DEPT_WITH_CHILDREN -> {
                    List<SysDeptDO> deptList = deptMapper.selectAllChildDeptIdsByParentId(deptId);
                    String collect = deptList.stream().map(dept -> dept.getId().toString()).collect(Collectors.joining(","));
                    dataScopeCondition = "dept_id IN (" + collect + ")";
                }
                case DEPT_ONLY -> {
                    dataScopeCondition = "dept_id IN (" + deptId + ")";

                }
                case SELF_ONLY -> {
                    dataScopeCondition = "create_by = " + "'" + user.getUserNameAndRealName() + "'";
                }
                default -> {
                    // 处理未知或更高权限（如 ALL）
                    dataScopeCondition = "1 = 0";
                }
            }
            session.set("loginUser", loginUser);
            session.set("dataScopeCondition", dataScopeCondition);
            session.set("tenantName", tenantDO == null ? "多租户平台" : tenantDO.getName());
        };
    }

    @Bean
    @Order(30)
    public AfterLoginEvent userPermissions() {
        return user -> {
            SaSession session = StpUtil.getSession();

            List<String> permissions = new ArrayList<>();
            Long userId = user.getId();
            // 1. 获取用户所有角色ID
            List<Long> roleIds = new SysUserRoleDO().selectList(new LambdaQueryWrapper<SysUserRoleDO>()
                            .eq(SysUserRoleDO::getUserId, userId))
                    .stream()
                    .map(SysUserRoleDO::getRoleId)
                    .collect(Collectors.toList());

            if (roleIds.isEmpty()) {
                session.set("permissions", permissions);
            }

            List<String> roleCodeList = roleMapper.selectBatchIds(roleIds).stream().map(SysRoleDO::getRoleCode).toList();
            session.set("roleCodeList", roleCodeList);

            String roleType;
            if (roleCodeList.contains("PLATFORM_ADMIN")) {
                roleType = "PLATFORM_ADMIN";
            } else if (roleCodeList.contains("TENANT_ADMIN")) {
                roleType = "TENANT_ADMIN";
            } else {
                roleType = "TENANT_USER";
            }

            List<SysMenuDO> baseMenus = new ArrayList<>();
            switch (roleType) {
                case "PLATFORM_ADMIN":
                    List<SysMenuDO> platformAdminMenus = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>()
                            .ne(SysMenuDO::getMenuScope, MenuScope.GLOBAL));
                    baseMenus.addAll(platformAdminMenus);
                    break;
                case "TENANT_ADMIN":
                    List<SysMenuDO> tenantAdminMenu = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>()
                            .in(SysMenuDO::getMenuScope, Arrays.asList(MenuScope.TENANT_ADMIN, MenuScope.TENANT))
                    );
                    baseMenus.addAll(tenantAdminMenu);
                    break;
                case "TENANT_USER":
                    List<Long> hasMenuIds = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDO>()
                            .in(SysRoleMenuDO::getRoleId, roleIds)
                    ).stream().map(SysRoleMenuDO::getMenuId).toList();
                    List<SysMenuDO> hasMenu = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>()
                            .eq(SysMenuDO::getMenuScope, MenuScope.TENANT)
                            .in(SysMenuDO::getId, hasMenuIds)
                    );
                    baseMenus.addAll(hasMenu);
                    break;
                default:
                    throw new RuntimeException("未知角色");
            }
            if (baseMenus.isEmpty()) {
                session.set("permissions", permissions);
            }
            List<String> list = baseMenus.stream().map(SysMenuDO::getPerms)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            session.set("permissions", list);
        };
    }
}
