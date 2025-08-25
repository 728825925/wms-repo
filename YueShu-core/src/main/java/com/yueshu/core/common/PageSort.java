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
    private String field;       // 排序字段名
    private boolean ascending;  // 是否升序（true=ASC, false=DESC）
}
