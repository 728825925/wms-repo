package com.yueshu.busi.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.busi.inventory.domain.entity.Attribute;
import com.yueshu.busi.inventory.domain.entity.CategoryAttr;
import com.yueshu.busi.inventory.domain.entity.CategoryDO;
import com.yueshu.busi.inventory.mapper.CategoryAttrMapper;
import com.yueshu.busi.inventory.mapper.CategoryMapper;
import com.yueshu.busi.inventory.mapper.AttributeMapper;
import com.yueshu.busi.inventory.service.CategoryService;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryServiceImpl extends BaseServiceImpl<CategoryMapper, CategoryDO> implements CategoryService {
    @Autowired
    private CategoryAttrMapper categoryAttrMapper;
    @Autowired
    private AttributeMapper attributeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindAttr(Long id, List<Long> attrIds) {
        if (attrIds == null || attrIds.size() > 20L) {
            throw new BusinessException(500, "该商品属性过多,请联系管理员梳理需求");
        }
        // 先删除后插入
        categoryAttrMapper.delete(new LambdaQueryWrapper<CategoryAttr>().eq(CategoryAttr::getCategoryId, id));

        List<CategoryAttr> list = attrIds.stream().map(attrId -> {
            CategoryAttr categoryAttr = new CategoryAttr();
            categoryAttr.setCategoryId(id);
            categoryAttr.setAttrId(attrId);
            return categoryAttr;
        }).toList();
        categoryAttrMapper.insert(list);
    }

    @Override
    public List<Attribute> getAttrByCategoryId(Long categoryId) {
        List<CategoryAttr> categoryAttrs = categoryAttrMapper.selectList(new LambdaQueryWrapper<CategoryAttr>().eq(CategoryAttr::getCategoryId, categoryId));
        if (categoryAttrs.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> list = categoryAttrs.stream().map(CategoryAttr::getAttrId).toList();
        return attributeMapper.selectBatchIds(list);
    }
}
