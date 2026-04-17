package com.yueshu.busi.inventory.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.StockRecordCreateDTO;
import com.yueshu.busi.inventory.domain.dto.StockRecordUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.StockRecordDO;
import com.yueshu.busi.inventory.domain.vo.StockRecordOrderVO;
import com.yueshu.busi.inventory.service.StockRecordService;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/stock-record")
public class StockRecordController extends BaseController<StockRecordDO, StockRecordCreateDTO, StockRecordUpdateDTO> {
    @Autowired
    private StockRecordService stockRecordService;

    @Override
    public String getPermissionPrefix() {
        return "skurecord";
    }

    @Override
    public List<SFunction<StockRecordDO, ?>> uniqueField() {
        return List.of();
    }

    @SaCheckPermission("skurecord:view")
    @GetMapping("/by-order/{orderId}")
    @Operation(summary = "按库存单据查询库存流水")
    public Result<List<StockRecordOrderVO>> listByOrder(@PathVariable Long orderId) {
        return Result.success(stockRecordService.listByOrderId(orderId));
    }

    @SaCheckPermission("skurecord:view")
    @PostMapping("/readable-list")
    @Operation(summary = "库存流水可读分页（含SKU/批次/库位信息）")
    public Result<PageResult<StockRecordOrderVO>> readableList(@RequestBody PageQuery<StockRecordDO> query) {
        return Result.success(stockRecordService.pageReadable(query));
    }
}
