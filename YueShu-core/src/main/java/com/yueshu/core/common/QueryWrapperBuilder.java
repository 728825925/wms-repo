package com.yueshu.core.common;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yueshu.core.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @author yuetao
 */
public class QueryWrapperBuilder<T> {
    public static <T> void applyConditions(QueryWrapper<T> wrapper, PageQuery<T> pageQuery) {
        // 1. 处理查询条件（conditions）
        if (pageQuery.getConditions() != null && !pageQuery.getConditions().isEmpty()) {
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
                    case BETWEEN:
                        if (value instanceof List<?>) {
                            List<LocalDateTime> list = ((List<?>) value).stream().map(QueryWrapperBuilder::convertIfTimeField).toList();
                            wrapper.between(field, list.get(0), list.get(1));
                        } else {
                            throw new IllegalArgumentException("IN operation requires a List type value");
                        }
                        break;
                    case GT:
                        wrapper.gt(field, QueryWrapperBuilder.convertIfTimeField(value));
                        break;
                    case LT:
                        wrapper.lt(field, QueryWrapperBuilder.convertIfTimeField(value));
                        break;
                    case GE:
                        wrapper.ge(field, QueryWrapperBuilder.convertIfTimeField(value));
                        break;
                    case LE:
                        wrapper.le(field, QueryWrapperBuilder.convertIfTimeField(value));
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
        }
        // 2. 处理排序条件
        if (pageQuery.getSortConditions() != null && !pageQuery.getSortConditions().isEmpty()) {
            for (PageSort sort : pageQuery.getSortConditions()) {
                String field = StringUtils.camelToSnake(sort.getField());
                if ("ASC".equals(sort.getOrder())) {
                    wrapper.orderByAsc(field);
                } else if ("DESC".equals(sort.getOrder())) {
                    wrapper.orderByDesc(field);
                }
            }
        } else {
            // 默认按 create_time 降序排序
            wrapper.orderByDesc("create_time");
        }
    }
    // 定义时间字段映射

    // 转换方法
    public static LocalDateTime convertIfTimeField(Object value) {
        if (value instanceof String) {
            try {
                return LocalDateTime.parse((String) value, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            } catch (Exception e) {
                // 如果格式不对，可以尝试其他格式，或抛出异常
                throw new IllegalArgumentException("Invalid datetime format: " + value);
            }
        }
        return null;
    }
}
