package com.yueshu.busi.customer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yueshu.busi.customer.domain.entity.CustomerDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CustomerMapper extends BaseMapper<CustomerDO> {
}
