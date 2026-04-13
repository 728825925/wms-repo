package com.yueshu.core.system.constant;

/**
 * 权限常量类
 */
public class PermissionConstants {

    /**
     * 系统管理权限前缀
     */
    public static final String SYSTEM_PREFIX = "system:";
    
    /**
     * 用户管理权限
     */
    public static final String USER_PREFIX = SYSTEM_PREFIX + "user:";
    public static final String USER_LIST = USER_PREFIX + "list";
    public static final String USER_ADD = USER_PREFIX + "add";
    public static final String USER_EDIT = USER_PREFIX + "edit";
    public static final String USER_DELETE = USER_PREFIX + "delete";
    public static final String USER_ASSIGN = USER_PREFIX + "assign";
    public static final String USER_RESET_PWD = USER_PREFIX + "reset-pwd";
    public static final String USER_LOCK = USER_PREFIX + "lock";
    
    /**
     * 角色管理权限
     */
    public static final String ROLE_PREFIX = SYSTEM_PREFIX + "role:";
    public static final String ROLE_LIST = ROLE_PREFIX + "list";
    public static final String ROLE_ADD = ROLE_PREFIX + "add";
    public static final String ROLE_EDIT = ROLE_PREFIX + "edit";
    public static final String ROLE_DELETE = ROLE_PREFIX + "delete";
    public static final String ROLE_ASSIGN = ROLE_PREFIX + "assign";
    
    /**
     * 菜单管理权限
     */
    public static final String MENU_PREFIX = SYSTEM_PREFIX + "menu:";
    public static final String MENU_LIST = MENU_PREFIX + "list";
    public static final String MENU_ADD = MENU_PREFIX + "add";
    public static final String MENU_EDIT = MENU_PREFIX + "edit";
    public static final String MENU_DELETE = MENU_PREFIX + "delete";
    
    /**
     * 部门管理权限
     */
    public static final String DEPT_PREFIX = SYSTEM_PREFIX + "dept:";
    public static final String DEPT_LIST = DEPT_PREFIX + "list";
    public static final String DEPT_ADD = DEPT_PREFIX + "add";
    public static final String DEPT_EDIT = DEPT_PREFIX + "edit";
    public static final String DEPT_DELETE = DEPT_PREFIX + "delete";
    
    /**
     * 超级管理员权限
     */
    public static final String SUPER_ADMIN = "*:*:*";
    
    /**
     * 角色常量
     */
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_USER = "user";
    public static final String ROLE_GUEST = "guest";
} 