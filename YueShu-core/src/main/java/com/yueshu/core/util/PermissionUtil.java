package com.yueshu.core.util;

import cn.dev33.satoken.stp.StpUtil;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.common.ResultCode;

import java.util.List;

/**
 * 权限管理工具类
 */
public class PermissionUtil {

    /**
     * 检查当前用户是否具有指定权限
     * @param permission 权限标识
     * @return 是否具有权限
     */
    public static boolean hasPermission(String permission) {
        return StpUtil.hasPermission(permission);
    }

    /**
     * 检查当前用户是否具有指定权限，如果没有则抛出异常
     * @param permission 权限标识
     */
    public static void checkPermission(String permission) {
        if (!hasPermission(permission)) {
            System.out.println("1111111");
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }

    /**
     * 检查当前用户是否具有指定角色
     * @param role 角色标识
     * @return 是否具有角色
     */
    public static boolean hasRole(String role) {
        return StpUtil.hasRole(role);
    }

    /**
     * 检查当前用户是否具有指定角色，如果没有则抛出异常
     * @param role 角色标识
     */
    public static void checkRole(String role) {
        if (!hasRole(role)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }

    /**
     * 检查当前用户是否具有超级管理员权限
     * @return 是否为超级管理员
     */
    public static boolean isSuperAdmin() {
        return hasRole("admin") || hasPermission("*:*:*");
    }

    /**
     * 获取当前用户的所有权限
     * @return 权限列表
     */
    public static List<String> getCurrentUserPermissions() {
        return StpUtil.getPermissionList();
    }

    /**
     * 获取当前用户的所有角色
     * @return 角色列表
     */
    public static List<String> getCurrentUserRoles() {
        return StpUtil.getRoleList();
    }

    /**
     * 获取当前用户ID
     * @return 用户ID
     */
    public static Long getCurrentUserId() {
        return StpUtil.getLoginIdAsLong();
    }

    /**
     * 检查是否为数据权限范围内的数据
     * @param deptId 部门ID
     * @return 是否有权限访问
     */
    public static boolean hasDataPermission(Long deptId) {
        // 超级管理员可以访问所有数据
        if (isSuperAdmin()) {
            return true;
        }
        
        // 这里可以根据实际的数据权限策略进行判断
        // 比如：用户只能访问自己部门及下级部门的数据
        // 具体实现需要根据业务需求来定义
        
        return true; // 暂时返回true，实际需要根据数据权限策略判断
    }

    /**
     * 检查是否为数据权限范围内的数据，如果没有权限则抛出异常
     * @param deptId 部门ID
     */
    public static void checkDataPermission(Long deptId) {
        if (!hasDataPermission(deptId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }
} 