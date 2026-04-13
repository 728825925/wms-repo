package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.CategoryCreateDTO;
import com.yueshu.busi.inventory.domain.dto.CategoryUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.Attribute;
import com.yueshu.busi.inventory.domain.entity.CategoryDO;
import com.yueshu.busi.inventory.service.CategoryService;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory/category")
public class CategoryController extends BaseController<CategoryDO, CategoryCreateDTO, CategoryUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "inventory:product";
    }

    @Override
    public List<SFunction<CategoryDO, ?>> uniqueField() {
        return List.of(CategoryDO::getName);
    }

    @Autowired
    private CategoryService categoryService;

    @PostMapping("/bind-attr/{id}")
    @Operation(summary = "给分类绑定属性")
    public Result<Void> bindAttr(@PathVariable("id") Long id,@RequestBody List<Long> attrIds) {
        categoryService.bindAttr(id,attrIds);
        return Result.success();
    }

    @GetMapping("/get-attr/{id}")
    @Operation(summary = "查看分类属性")
    public Result<List<Attribute>> getAttr(@PathVariable("id") Long id) {
        return Result.success(categoryService.getAttrByCategoryId(id));
    }

}
