package com.yueshu.busi.customer.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

/**
 * 客户店铺类型
 */
public enum StoreType implements BaseEnum {
    GROCERY("GROCERY", "小卖部"),
    SUPERMARKET("SUPERMARKET", "超市"),
    INDIVIDUAL("INDIVIDUAL", "个体户"),
    CONVENIENCE("CONVENIENCE", "便利店"),
    WHOLESALE("WHOLESALE", "批发部"),
    OTHER("OTHER", "其他");

    @EnumValue
    private final String value;
    private final String label;

    StoreType(String value, String label) {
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
        return "store_type";
    }

    @Override
    public String getDictName() {
        return "店铺类型";
    }
}
