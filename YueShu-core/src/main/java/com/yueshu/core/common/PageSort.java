package com.yueshu.core.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageSort {
    // 排序字段名
    private String field;
    // 是否升序（true=ASC, false=DESC）
    private String order;
}
