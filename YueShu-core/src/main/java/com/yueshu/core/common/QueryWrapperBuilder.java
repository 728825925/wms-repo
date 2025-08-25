package com.yueshu.core.common;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yueshu.core.util.StringUtils;

import java.util.List;

/**
 * @author yuetao
 */
public class QueryWrapperBuilder<T> {
    public static <T> void applyConditions(QueryWrapper<T> wrapper, PageQuery<T> pageQuery) {
        if (pageQuery.getConditions() == null || pageQuery.getConditions().isEmpty()) {
            return;
        }
        for (Condition condition : pageQuery.getConditions()) {
            String field = StringUtils.camelToSnake(condition.getField());
            Object value = condition.getValue();
            Condition.Operator operator = condition.getOperator();

            switch (operator) {
                case EQ:
                    wrapper.eq(field, value);
                    break;
                case NE:
                    wrapper.ne(field, value);
                    break;
                case LIKE:
                    wrapper.like(field, value);
                    break;
                case GT:
                    if (value instanceof Long) {
                        wrapper.gt(field, new java.sql.Timestamp((Long) value));
                    }
                    break;
                case LT:
                    if (value instanceof Long) {
                        wrapper.lt(field, new java.sql.Timestamp((Long) value));
                    }
                    break;
                case GE:
                    if (value instanceof Long) {
                        wrapper.ge(field, new java.sql.Timestamp((Long) value));
                    }
                    break;
                case LE:
                    if (value instanceof Long) {
                        wrapper.le(field, new java.sql.Timestamp((Long) value));
                    }
                    break;
                case IN:
                    if (value instanceof List<?>) {
                        wrapper.in(field, (List<?>) value);
                    } else {
                        throw new IllegalArgumentException("IN operation requires a List type value");
                    }
                    break;
                case NOT_IN:
                    if (value instanceof List<?>) {
                        wrapper.notIn(field, (List<?>) value);
                    } else {
                        throw new IllegalArgumentException("NOT_IN operation requires a List type value");
                    }
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported operator: " + operator);
            }
        }
        // 处理排序条件
        if (pageQuery.getSortConditions() != null && !pageQuery.getSortConditions().isEmpty()) {
            for (PageSort sort : pageQuery.getSortConditions()) {
                String field = StringUtils.camelToSnake(sort.getField());
                if (sort.isAscending()) {
                    wrapper.orderByAsc(field);
                } else {
                    wrapper.orderByDesc(field);
                }
            }
        } else {
            // 默认按 create_time 降序排序
            wrapper.orderByDesc("create_time");
        }
    }
}
