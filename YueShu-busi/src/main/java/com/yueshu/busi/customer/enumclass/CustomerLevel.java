package com.yueshu.busi.customer.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CustomerLevel {
    NORMAL("NORMAL", "普通"),
    VIP("VIP", "VIP"),
    WHOLESALE("WHOLESALE", "批发"),
    INTERNAL("INTERNAL", "内部");

    @EnumValue
    @JsonValue
    private final String value;
    private final String label;
}

