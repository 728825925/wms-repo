package com.yueshu.core.system.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

/**
 * @author yuetao
 * 角色类型
 */

public enum RoleType implements BaseEnum {
    PLATFORM_ADMIN("PLATFORM_ADMIN", "平台管理员"),

    TENANT_ADMIN("TENANT_ADMIN", "租户管理员"),

    NORMAL_ROLE("NORMAL_ROLE", "常规角色");

    // mybatis识别value 数据库存字符串
    @EnumValue
    private final String value;
    private final String label;

    RoleType(String value, String label) {
        this.value = value;
        this.label = label;
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public String getLabel() {
        return label;
    }

    @Override
    public String getDictCode() {
        return "role_type";
    }

    @Override
    public String getDictName() {
        return "角色类型";
    }

}
