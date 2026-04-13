package com.yueshu.core.rustfs;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

/**
 * @author yuetao
 */
public enum BizModule implements BaseEnum {

    AVATAR("AVATAR", "头像"),
    PRODUCT("PRODUCT", "产品"),
    CUSTOMER("CUSTOMER", "客户"),
    SUPPLIER("SUPPLIER", "供应商"),
    EMPLOYEE("EMPLOYEE", "员工"),
    ORDER("ORDER", "订单"),
    BRAND("BRAND", "品牌"),
    INVENTORY("INVENTORY", "库存"),
    PURCHASE("PURCHASE", "采购"),
    SHIPPING("SHIPPING", "物流"),
    RETURN("RETURN", "退货"),
    QUALITY("QUALITY", "质检"),
    SALES("SALES", "销售"),
    FINANCE("FINANCE", "财务"),
    REPORT("REPORT", "报表"),
    CONTRACT("CONTRACT", "合同"),
    SELF("SELF", "个人"),
    COMMON("COMMON", "通用");

    @EnumValue
    private final String value;
    private final String label;

    BizModule(String value, String label) {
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
        return "biz_module";
    }

    @Override
    public String getDictName() {
        return "业务模块";
    }
}
