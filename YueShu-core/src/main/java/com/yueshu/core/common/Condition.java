package com.yueshu.core.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Condition {
    private String field;
    private Operator operator;
    private Object value;

    public enum Operator {
        EQ, NE, LIKE, NOT_LIKE, GT, LT, GE, LE, IN, NOT_IN, IS_NULL, IS_NOT_NULL, BETWEEN
    }


}
