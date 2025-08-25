package com.yueshu.core.handler;

import com.yueshu.core.annotation.DataPermission;
import com.yueshu.core.util.PermissionUtil;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Before;

/**
 * 数据权限拦截器
 */
//@Aspect
//@Component
public class DataPermissionInterceptor {

    /**
     * 在方法执行前进行数据权限检查
     * @param joinPoint 连接点
     * @param dataPermission 数据权限注解
     * 实际应用场景
     * 用户管理：用户只能管理自己部门及下级部门的用户
     * 部门管理：用户只能查看和管理自己权限范围内的部门
     * 数据报表：用户只能查看自己部门相关的数据报表
     * 业务数据：确保业务数据按照组织架构进行隔离
     */
    @Before("@annotation(dataPermission)")
    public void beforeMethod(JoinPoint joinPoint, DataPermission dataPermission) {
        if (!dataPermission.enabled()) {
            return;
        }
        
        // 超级管理员不需要数据权限控制
        if (PermissionUtil.isSuperAdmin()) {
            return;
        }
        
        // 获取方法参数
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return;
        }
        
        // 检查参数中的部门ID
        for (Object arg : args) {
            if (arg != null) {
                checkDataPermission(arg, dataPermission);
            }
        }
    }
    
    /**
     * 检查数据权限
     * @param obj 对象
     * @param dataPermission 数据权限注解
     */
    private void checkDataPermission(Object obj, DataPermission dataPermission) {
        try {
            // 通过反射获取部门ID字段
            String deptField = dataPermission.deptField();
            java.lang.reflect.Field field = obj.getClass().getDeclaredField(deptField);
            field.setAccessible(true);
            Object deptId = field.get(obj);
            
            if (deptId instanceof Long) {
                PermissionUtil.checkDataPermission((Long) deptId);
            }
        } catch (Exception e) {
            // 如果获取字段失败，说明该对象没有部门ID字段，跳过检查
        }
    }
} 