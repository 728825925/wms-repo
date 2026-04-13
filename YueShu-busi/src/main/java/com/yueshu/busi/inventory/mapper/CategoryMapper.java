package com.yueshu.busi.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yueshu.busi.inventory.domain.entity.CategoryDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<CategoryDO> {
}
