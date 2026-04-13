package com.yueshu.core.common;

/**
 * 响应状态码枚举
 */
public enum ResultCode {
    SUCCESS(20000, "操作成功"),
    FAILED(500, "服务器内部错误"),
    HAS_RELATIONS(500,"存在关联数据,删除失败"),
    VALIDATE_FAILED(400, "参数校验失败"),
    UNAUTHORIZED(401, "未授权或token已过期"),
    FORBIDDEN(403, "无相关权限"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    PARAMETER_NO_DATA(4001,"请求中包含无数据的参数"),
    UNIQUENESS_CHECK_FAILED(4002,"数据唯一性校验失败,请检查编码、名称、单号等关键信息"),
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务不可用"),

    // 业务相关状态码
    USER_NOT_EXIST(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "密码输入错误"),
    USER_ACCOUNT_LOCKED(1003, "用户账号被锁定"),
    USER_NOT_LOGIN(1004, "用户未登录"),
    USER_MAX_COUNT_LIMIT(1005, "租户用户数量达到最大值"),


    // 用户管理相关
    USER_ACCOUNT_EXISTS(1005, "用户名已存在"),
    USER_ADD_FAILED(1006, "新增用户失败"),
    USER_UPDATE_FAILED(1007, "更新用户失败"),
    USER_DELETE_FAILED(1008, "删除用户失败"),
    USER_RESET_PWD_FAILED(1009, "重置密码失败"),
    USER_LOCK_FAILED(1010, "用户锁定操作失败"),
    SUPER_ADMIN_PROTECTED(1011, "超级管理员受保护，不能执行此操作"),
    
    // 角色管理相关
    ROLE_NOT_EXIST(1101, "角色不存在"),
    ROLE_CODE_EXISTS(1102, "角色编码已存在"),
    ROLE_NAME_EXISTS(1102, "角色名称已存在"),
    ROLE_ADD_FAILED(1103, "新增角色失败"),
    ROLE_UPDATE_FAILED(1104, "更新角色失败"),
    ROLE_DELETE_FAILED(1105, "删除角色失败"),
    SUPER_ADMIN_ROLE_PROTECTED(1106, "超级管理员角色受保护，不能执行此操作"),
    
    // 菜单管理相关
    MENU_NOT_EXIST(1201, "菜单不存在"),
    MENU_CODE_EXISTS(1202, "菜单编码已存在"),
    MENU_ADD_FAILED(1203, "新增菜单失败"),
    MENU_UPDATE_FAILED(1204, "更新菜单失败"),
    MENU_DELETE_FAILED(1205, "删除菜单失败"),
    MENU_HAS_CHILDREN(1206, "菜单存在子菜单，不能删除"),
    MENU_CIRCULAR_REFERENCE(1207, "菜单不能设置为自己的子菜单"),
    
    // 部门管理相关
    DEPT_NOT_EXIST(1301, "部门不存在"),
    DEPT_CODE_EXISTS(1302, "部门编码已存在"),
    DEPT_ADD_FAILED(1303, "新增部门失败"),
    DEPT_UPDATE_FAILED(1304, "更新部门失败"),
    DEPT_DELETE_FAILED(1305, "删除部门失败"),
    DEPT_HAS_CHILDREN(1306, "部门存在子部门，不能删除"),
    DEPT_HAS_USERS(1307, "部门存在用户，不能删除"),
    DEPT_CIRCULAR_REFERENCE(1308, "部门不能设置为自己的子部门"),
    PARENT_DEPT_NOT_EXIST(1309, "父部门不存在");
    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
