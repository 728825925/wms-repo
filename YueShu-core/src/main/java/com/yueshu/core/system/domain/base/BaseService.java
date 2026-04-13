package com.yueshu.core.system.domain.base;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.QueryWrapperBuilder;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.lang.reflect.ParameterizedType;
import java.util.Collection;
import java.util.List;

/**
 * @author yuetao
 */
public interface BaseService<T extends BaseDO<T>> extends IService<T> {
    // 校验唯一性
    default void uniqueCheck(T entity, List<SFunction<T, ?>> uniqueField) {
        if (uniqueField.isEmpty()) {
            return;
        }
        LambdaQueryWrapper<T> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        uniqueField.forEach(function -> {
            lambdaQueryWrapper.eq(function, function.apply(entity));
        });

        if (entity.getId() != null) {
            lambdaQueryWrapper.ne(BaseDO::getId, entity.getId());
        }
        long count = this.count(lambdaQueryWrapper);
        if (count > 0) {
            throw new BusinessException(ResultCode.UNIQUENESS_CHECK_FAILED);
        }
    }

    // 基础分页查询
    default PageResult<T> basePageList(PageQuery<T> query) {
        long pageNum = query.getPageNum();
        long pageSize = query.getPageSize();

        QueryWrapper<T> wrapper = new QueryWrapper<>();
        QueryWrapperBuilder.applyConditions(wrapper, query);

        Page<T> page = this.page(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.success(page);
    }

    // 基础新增
    @Transactional(rollbackFor = Exception.class)
    default T baseSave(Object obj, List<SFunction<T, ?>> uniqueField)  {
        T entity;
        try {
            entity = getEntityClass().getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        BeanUtils.copyProperties(obj, entity);

        this.uniqueCheck(entity, uniqueField);
        this.save(entity);
        return entity;
    }

    // 基础更新
    @Transactional(rollbackFor = Exception.class)
    default void baseUpdate(Object obj, List<SFunction<T, ?>> uniqueField)  {
        T instance;
        try {
            instance = getEntityClass().getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        BeanUtils.copyProperties(obj, instance);
        Long id = instance.getId();

        T exist = this.getById(id);
        BeanUtils.copyProperties(obj, exist);

        this.uniqueCheck(exist, uniqueField);
        this.updateById(exist);
    }

    @Transactional(rollbackFor = Exception.class)
    default void baseDeleteById(Serializable id) {
        this.removeById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    default void baseDeleteByIds(Collection<?> idList) {
        this.removeBatchByIds(idList);
    }

    @SuppressWarnings("unchecked")
    @Override
    default Class<T> getEntityClass() {
        ParameterizedType type = (ParameterizedType) getClass().getGenericSuperclass();
        return (Class<T>) type.getActualTypeArguments()[0];
    }
}
