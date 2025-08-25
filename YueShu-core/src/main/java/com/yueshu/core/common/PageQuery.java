package com.yueshu.core.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 通用分页查询参数封装类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageQuery<T> {
    private Long pageNum;
    private Long pageSize;
    private List<Condition> conditions;
    private List<PageSort> sortConditions;

    /**
     * 获取 pageNum，若为空则返回默认值 1
     */
    public Long getPageNum() {
        return pageNum == null ? 1L : pageNum;
    }

    /**
     * 获取 pageSize，若为空则返回默认值 10
     */
    public Long getPageSize() {
        return pageSize == null ? 10L : Math.min(Math.max(pageSize, 1L), 100L); // 可加范围限制
    }
}
