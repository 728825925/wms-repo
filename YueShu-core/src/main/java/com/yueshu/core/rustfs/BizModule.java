package com.yueshu.core.rustfs;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

/**
 * @author yuetao
 */
public enum BizModule implements BaseEnum {

    PUBLIC_ASSETS("public-assets", "静态资源"),
    AVATAR("avatar", "头像"),
    PRODUCT("product", "产品"),
    CUSTOMER("customer", "客户"),
    SUPPLIER("supplier", "供应商"),
    EMPLOYEE("employee", "员工"),
    ORDER("order", "订单"),
    BRAND("brand", "品牌"),
    INVENTORY("inventory", "库存"),
    PURCHASE("purchase", "采购"),
    SHIPPING("shipping", "物流"),
    RETURN("return", "退货"),
    QUALITY("quality", "质检"),
    SALES("sales", "销售"),
    FINANCE("finance", "财务"),
    REPORT("report", "报表"),
    CONTRACT("contract", "合同"),
    SELF("self", "个人"),
    COMMON("public-assets", "通用");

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
