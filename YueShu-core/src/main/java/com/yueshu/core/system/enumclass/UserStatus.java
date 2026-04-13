package com.yueshu.core.system.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum UserStatus implements BaseEnum {
    ACTIVE("ACTIVE", "启用"),
    SUSPENDED("SUSPENDED", "已冻结");

    // mybatis识别value 数据库存字符串
    @EnumValue
    private final String value;
    private final String label;

    UserStatus(String value, String label) {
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
        return "user_status";
    }
    @Override
    public String getDictName() {
        return "用户状态";
    }

}
