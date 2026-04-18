package com.yueshu.busi.inventory.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PriceCalcType {
    FIXED("FIXED", "固定价"),
    RATE("RATE", "倍率");

    @EnumValue
    @JsonValue
    private final String value;
    private final String label;
}

