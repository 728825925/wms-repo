package com.yueshu.core.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yueshu.core.system.domain.entity.TenantDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author yuetao
 */
@Mapper
public interface TenantMapper extends BaseMapper<TenantDO> {
}
