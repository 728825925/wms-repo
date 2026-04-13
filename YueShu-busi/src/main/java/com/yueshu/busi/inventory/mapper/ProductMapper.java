package com.yueshu.busi.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yueshu.busi.inventory.domain.entity.ProductDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<ProductDO> {
}
