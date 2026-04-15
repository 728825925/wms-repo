package com.yueshu.busi.inventory.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.*;
import com.yueshu.busi.inventory.domain.entity.Sku;
import com.yueshu.busi.inventory.domain.vo.SkuQuery;
import com.yueshu.busi.inventory.service.SkuService;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory/sku")
public class SkuController extends BaseController<Sku, SkuStockCreateDTO, SkuStockUpdateDTO> {
    @Autowired
    private SkuService skuService;

    @Override
    public String getPermissionPrefix() {
        return "inventory:product";
    }

    @Override
    public List<SFunction<Sku, ?>> uniqueField() {
        return List.of(Sku::getSkuCode);
    }

    @PostMapping("/bind-main-image")
    @Operation(summary = "绑定SKU主图")
    public Result<Void> bindMainImage(@Valid @RequestBody SkuBindMainImageDTO dto) {
        skuService.bindMainImage(dto.getSkuId(), dto.getFileRecordId());
        return Result.success();
    }

    @PostMapping("/stock-change")
    @Operation(summary = "SKU库存变更(入库/出库)")
    public Result<Void> changeStock(@Valid @RequestBody SkuStockChangeDTO dto) {
        skuService.changeStock(dto.getSkuId(), dto.getChangeQty(), dto.getBizType(), dto.getBizNo(), dto.getBatchNo());
        return Result.success();
    }

    @SaCheckPermission("inventory:product:delete")
    @PostMapping("/batch-delete-cascade")
    @Operation(summary = "批量删除SKU并级联清理关联数据")
    public Result<Void> batchDeleteCascade(@RequestBody List<Long> skuIds) {
        skuService.batchDeleteCascade(skuIds);
        return Result.success();
    }

    @GetMapping("/getAllCategoryAndBrand")
    @Operation(summary = "获取所有分类和品牌")
    public Result<CategoryAndBrandVO> getAllCategoryAndBrand() {
        return Result.success(skuService.getCategoryAndBrand());
    }

    @SaCheckPermission("inventory:product:view")
    @PostMapping("/list")
    @Operation(summary = "分页查询Sku")
    public Result<PageResult<SkuQuery>> querySku(@RequestBody PageQuery<Sku> query,
                                                 @RequestParam(required = false) Long categoryId,
                                                 @RequestParam(required = false) List<Long> brandIds,
                                                 @RequestParam(required = false) String productName,
                                                 @RequestParam(required = false) String barCode,
                                                 @RequestParam(required = false) Long stockQuantityBegin,
                                                 @RequestParam(required = false) Long stockQuantityEnd

                                                 ) {
        return Result.success(skuService.querySku(query, categoryId, brandIds, productName, barCode, stockQuantityBegin, stockQuantityEnd));
    }
}
