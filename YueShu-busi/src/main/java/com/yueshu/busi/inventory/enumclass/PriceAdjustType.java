package com.yueshu.busi.inventory.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PriceAdjustType {
    RATE("RATE", "比例"),
    AMOUNT("AMOUNT", "固定金额");

    @EnumValue
    @JsonValue
    private final String value;
    private final String label;
}

