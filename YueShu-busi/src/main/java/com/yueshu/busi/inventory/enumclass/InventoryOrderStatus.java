package com.yueshu.busi.inventory.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.yueshu.core.system.constant.BaseEnum;

public enum InventoryOrderStatus implements BaseEnum {
    DRAFT("DRAFT", "草稿"),
    PENDING_APPROVAL("PENDING_APPROVAL", "待审批"),
    APPROVED("APPROVED", "已审批"),
    REJECTED("REJECTED", "已驳回"),
    EXECUTED("EXECUTED", "已过账"),
    CANCELLED("CANCELLED", "已作废");

    @EnumValue
    private final String value;
    private final String label;

    InventoryOrderStatus(String value, String label) {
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
        return "inventory_order_status";
    }

    @Override
    public String getDictName() {
        return "库存单据状态";
    }
}

