package com.yueshu.core.annotation;

import java.lang.annotation.*;

/**
 * 数据权限注解
 * 用于标记需要进行数据权限控制的方法
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermission {
    
    /**
     * 部门字段名，默认为deptId
     */
    String deptField() default "deptId";
    
    /**
     * 用户字段名，默认为userId
     */
    String userField() default "userId";
    
    /**
     * 是否启用数据权限控制
     */
    boolean enabled() default true;
} 