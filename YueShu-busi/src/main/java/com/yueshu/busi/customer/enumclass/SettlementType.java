package com.yueshu.busi.customer.enumclass;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SettlementType {
    CASH("CASH", "现结"),
    MONTHLY_30("MONTHLY_30", "月结30天"),
    MONTHLY_60("MONTHLY_60", "月结60天");

    @EnumValue
    @JsonValue
    private final String value;
    private final String label;
}

