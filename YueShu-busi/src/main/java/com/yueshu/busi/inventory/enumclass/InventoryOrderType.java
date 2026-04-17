package com.yueshu.busi.inventory.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum InventoryOrderType implements BaseEnum {
    PURCHASE_IN("PURCHASE_IN", "采购入库", true),
    RETURN_IN("RETURN_IN", "退货入库", true),
    EXCHANGE_IN("EXCHANGE_IN", "换货入库", true),
    SALE_OUT("SALE_OUT", "销售出库", true),
    EXCHANGE_OUT("EXCHANGE_OUT", "换货出库", true),
    OTHER_OUT("OTHER_OUT", "其他出库", true),
    STOCK_TAKE("STOCK_TAKE", "库存盘点", false),
    STOCK_LOSS("STOCK_LOSS", "报损出库", false);

    @EnumValue
    private final String value;
    private final String label;
    /** 是否自动审批（true=系统自动审批，false=人工审批） */
    private final boolean autoApprove;

    InventoryOrderType(String value, String label, boolean autoApprove) {
        this.value = value;
        this.label = label;
        this.autoApprove = autoApprove;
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
        return "inventory_order_type";
    }

    @Override
    public String getDictName() {
        return "库存单据类型";
    }

    public boolean isAutoApprove() {
        return autoApprove;
    }
}

