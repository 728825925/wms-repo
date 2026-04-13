package com.yueshu.core.system.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum TenantStatus implements BaseEnum {

    ACTIVE("ACTIVE", "启用"),

    TRIAL("TRIAL", "试用中"),

    EXPIRED("EXPIRED", "已过期"),

    SUSPENDED("SUSPENDED", "已冻结"),

    DISABLED("DISABLED", "已停用"),

    DELETED("DELETED", "已删除");
    // mybatis识别value 数据库存字符串
    @EnumValue
    private final String value;
    private final String label;

    TenantStatus(String value, String label) {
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
        return "tenant_status";
    }

    @Override
    public String getDictName() {
        return "租户状态";
    }
}

