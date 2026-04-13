package com.yueshu.core.system.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum MenuType implements BaseEnum {
    C("C", "目录"),
    M("M", "菜单"),
    B("B", "按钮");

    @EnumValue
    private final String value;
    private final String label;

    MenuType(String value, String label) {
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
        return "menu_type";
    }

    @Override
    public String getDictName() {
        return "菜单类型";
    }

}
