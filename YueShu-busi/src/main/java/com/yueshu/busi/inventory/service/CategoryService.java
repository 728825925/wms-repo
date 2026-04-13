package com.yueshu.busi.inventory.service;

import com.yueshu.busi.inventory.domain.entity.Attribute;
import com.yueshu.busi.inventory.domain.entity.CategoryDO;
import com.yueshu.core.system.domain.base.BaseService;

import java.util.List;

public interface CategoryService extends BaseService<CategoryDO> {
    void bindAttr(Long id, List<Long> attrIds);

    List<Attribute> getAttrByCategoryId(Long categoryId);
}
