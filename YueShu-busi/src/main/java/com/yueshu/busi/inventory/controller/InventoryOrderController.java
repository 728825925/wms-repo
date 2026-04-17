package com.yueshu.busi.inventory.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.InventoryOrderApproveDTO;
import com.yueshu.busi.inventory.domain.dto.InventoryOrderCancelDTO;
import com.yueshu.busi.inventory.domain.dto.InventoryOrderCreateDTO;
import com.yueshu.busi.inventory.domain.dto.InventoryOrderExchangeCreateDTO;
import com.yueshu.busi.inventory.domain.dto.InventoryOrderSubmitDTO;
import com.yueshu.busi.inventory.domain.entity.InventoryOrderDO;
import com.yueshu.busi.inventory.domain.vo.InventoryOrderDetailVO;
import com.yueshu.busi.inventory.domain.vo.InventoryOrderItemVO;
import com.yueshu.busi.inventory.service.InventoryOrderService;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/inventory/order")
public class InventoryOrderController extends BaseController<InventoryOrderDO, InventoryOrderDO, InventoryOrderDO> {
    @Autowired
    private InventoryOrderService inventoryOrderService;

    @Override
    public String getPermissionPrefix() {
        return "inventory-order";
    }

    @Override
    public List<SFunction<InventoryOrderDO, ?>> uniqueField() {
        return List.of(InventoryOrderDO::getOrderNo);
    }

    @SaCheckPermission("inventory-order:add")
    @PostMapping("/create")
    @Operation(summary = "创建库存单据")
    public Result<Long> create(@Valid @RequestBody InventoryOrderCreateDTO dto) {
        return Result.success(inventoryOrderService.createOrder(dto));
    }

    @SaCheckPermission("inventory-order:view")
    @GetMapping("/detail/{orderId}")
    @Operation(summary = "库存单据详情")
    public Result<InventoryOrderDetailVO> detail(@PathVariable Long orderId) {
        return Result.success(inventoryOrderService.detail(orderId));
    }

    @SaCheckPermission("inventory-order:view")
    @GetMapping("/items/{orderId}")
    @Operation(summary = "库存单据明细")
    public Result<List<InventoryOrderItemVO>> items(@PathVariable Long orderId) {
        return Result.success(inventoryOrderService.items(orderId));
    }

    @SaCheckPermission("inventory-order:edit")
    @PostMapping("/submit")
    @Operation(summary = "提交库存单据（常规场景自动审批）")
    public Result<Void> submit(@Valid @RequestBody InventoryOrderSubmitDTO dto) {
        inventoryOrderService.submit(dto);
        return Result.success();
    }

    @SaCheckPermission("inventory-order:edit")
    @SaCheckRole("TENANT_ADMIN")
    @PostMapping("/approve")
    @Operation(summary = "审批库存单据（盘点/报损等人工审批）")
    public Result<Void> approve(@Valid @RequestBody InventoryOrderApproveDTO dto) {
        inventoryOrderService.approve(dto);
        return Result.success();
    }

    @SaCheckPermission("inventory-order:edit")
    @PostMapping("/execute/{orderId}")
    @Operation(summary = "手动过账库存单据")
    public Result<Void> execute(@PathVariable Long orderId) {
        inventoryOrderService.execute(orderId);
        return Result.success();
    }

    @SaCheckPermission("inventory-order:edit")
    @PostMapping("/cancel")
    @Operation(summary = "作废库存单据")
    public Result<Void> cancel(@Valid @RequestBody InventoryOrderCancelDTO dto) {
        inventoryOrderService.cancel(dto.getOrderId(), dto.getRemark());
        return Result.success();
    }

    @SaCheckPermission("inventory-order:add")
    @PostMapping("/exchange/create")
    @Operation(summary = "换货一键创建（旧货入库 + 新货出库）")
    public Result<Map<String, Long>> exchangeCreate(@Valid @RequestBody InventoryOrderExchangeCreateDTO dto) {
        return Result.success(inventoryOrderService.createExchange(dto));
    }
}

