package com.yueshu.busi.inventory.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PriceSource {
    MANUAL("MANUAL", "手工输入"),
    CUSTOMER_SPECIAL("CUSTOMER_SPECIAL", "客户专属价"),
    CUSTOMER_LEVEL("CUSTOMER_LEVEL", "客户等级价"),
    SETTLEMENT_TABLE("SETTLEMENT_TABLE", "结算价目表"),
    SETTLEMENT_ADJUST("SETTLEMENT_ADJUST", "结算加价规则"),
    STANDARD("STANDARD", "标准价");

    @EnumValue
    @JsonValue
    private final String value;
    private final String label;
}

