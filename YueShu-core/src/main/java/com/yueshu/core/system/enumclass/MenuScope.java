package com.yueshu.core.system.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum MenuScope implements BaseEnum {
    PLATFORM("PLATFORM", "平台管理员"),
    TENANT("TENANT", "普通租户"),
    TENANT_ADMIN("TENANT_ADMIN", "租户管理员"),
    GLOBAL("GLOBAL", "通用");
    // mybatis识别value 数据库存字符串
    @EnumValue
    private final String value;
    private final String label;

    MenuScope(String value, String label) {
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
        return "menu_scope";
    }
    @Override
    public String getDictName() {
        return "菜单作用域";
    }
}
