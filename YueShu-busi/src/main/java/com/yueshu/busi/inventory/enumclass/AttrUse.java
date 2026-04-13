package com.yueshu.busi.inventory.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum AttrUse implements BaseEnum {
    TEXT("TEXT", "文本参数(描述商品SPU)"),
    SALE("SALE", "销售参数(决定库存SKU)");

    // mybatis识别value 数据库存字符串
    @EnumValue
    private final String value;
    private final String label;

    AttrUse(String value, String label) {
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
        return "attr_use";
    }
    @Override
    public String getDictName() {
        return "参数作用";
    }
}
