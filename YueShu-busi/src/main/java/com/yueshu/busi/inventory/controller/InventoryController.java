package com.yueshu.busi.inventory.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.InventoryBatchRecommendDTO;
import com.yueshu.busi.inventory.domain.dto.InventorySkuLocationBindDTO;
import com.yueshu.busi.inventory.domain.entity.InventoryDO;
import com.yueshu.busi.inventory.domain.vo.InventoryBatchRecommendVO;
import com.yueshu.busi.inventory.service.InventoryService;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/inventory")
public class InventoryController extends BaseController<InventoryDO, InventoryDO, InventoryDO> {
    @Autowired
    private InventoryService inventoryService;

    @Override
    public String getPermissionPrefix() {
        return "sku";
    }

    @Override
    public List<SFunction<InventoryDO, ?>> uniqueField() {
        return List.of(
                InventoryDO::getSkuId,
                InventoryDO::getWarehouseId,
                InventoryDO::getLocationId,
                InventoryDO::getBatchCode
        );
    }

    @SaCheckPermission("skubatch:view")
    @PostMapping("/recommend-outbound-batch")
    @Operation(summary = "出库批次推荐（FIFO/FEFO）")
    public Result<InventoryBatchRecommendVO> recommendOutboundBatch(@Valid @RequestBody InventoryBatchRecommendDTO dto) {
        return Result.success(inventoryService.recommendOutboundBatch(dto));
    }

    @SaCheckPermission("skubatch:view")
    @PostMapping("/recommend-outbound-batches")
    @Operation(summary = "出库批次推荐列表（用于自动拆分多批次）")
    public Result<List<InventoryBatchRecommendVO>> recommendOutboundBatches(@Valid @RequestBody InventoryBatchRecommendDTO dto) {
        return Result.success(inventoryService.recommendOutboundBatches(dto));
    }

}

