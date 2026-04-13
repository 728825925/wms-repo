package com.yueshu.busi.inventory.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum AttrType implements BaseEnum {
    TEXT("TEXT", "文本输入(品牌、型号、简单的参数)"),
    TEXT_AREA("TEXT_AREA", "多行文本域(商品详情、包装清单、成分表等)"),
    SELECT("SELECT", "下拉选择框(尺码 (S/M/L)、材质、风格等)"),
    RADIO("RADIO", "单选按钮(适用于 是否保修、是否包邮等 快速二选一)"),
    NUMBER("NUMBER", "数字输入框(重量、体积、适用年龄等 限制只能输数字)"),
    DATE("DATE", "日期选择器(生产日期、上市时间等 规范日期格式)");

    // mybatis识别value 数据库存字符串
    @EnumValue
    private final String value;
    private final String label;

    AttrType(String value, String label) {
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
        return "attr_type";
    }
    @Override
    public String getDictName() {
        return "商品属性input类型";
    }
}
