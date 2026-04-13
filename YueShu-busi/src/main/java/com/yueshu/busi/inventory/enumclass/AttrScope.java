package com.yueshu.busi.inventory.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum AttrScope implements BaseEnum {
    GLOBAL("GLOBAL", "通用"),
    CATEGORY("CATEGORY", "商品类别");
    // mybatis识别value 数据库存字符串
    @EnumValue
    private final String value;
    private final String label;

    AttrScope(String value, String label) {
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
        return "attr_scope";
    }
    @Override
    public String getDictName() {
        return "商品属性作用域";
    }
}
