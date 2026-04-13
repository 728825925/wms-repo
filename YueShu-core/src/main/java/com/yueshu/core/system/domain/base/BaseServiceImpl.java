package com.yueshu.core.system.domain.base;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @author yuetao
 */
public abstract class BaseServiceImpl<M extends BaseMapper<T>, T extends BaseDO<T>> extends ServiceImpl<M, T> implements BaseService<T> {

}
