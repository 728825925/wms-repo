package com.yueshu.core.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.QueryWrapperBuilder;

import java.util.function.BiFunction;

public class PageUtils {
    /**
     * 构建分页查询并执行查询逻辑
     *
     * @param query         分页参数对象
     * @param queryExecutor 查询执行器（如 userMapper::selectPage）
     * @param <T>           实体类型
     * @return 分页结果
     */

    public static <T> PageResult<T> buildPage(PageQuery<T> query,
                                              BiFunction<Page<T>, QueryWrapper<T>, Page<T>> queryExecutor) {
        // 校验 pageNum / pageSize
        long pageNum = Math.max(1, query.getPageNum() == null ? 1 : query.getPageNum());
        long pageSize = Math.max(1, Math.min(query.getPageSize() == null ? 10 : query.getPageSize(), 100));

        Page<T> page = new Page<>(pageNum, pageSize);

        QueryWrapper<T> wrapper = new QueryWrapper<>();
        QueryWrapperBuilder.applyConditions(wrapper, query);

        Page<T> result = queryExecutor.apply(page, wrapper);
        return PageResult.success(result);
    }
}
