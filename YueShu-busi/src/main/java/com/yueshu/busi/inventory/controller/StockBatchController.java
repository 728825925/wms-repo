package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.StockBatchCreateDTO;
import com.yueshu.busi.inventory.domain.dto.StockBatchUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.StockBatchDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/stock-batch")
public class StockBatchController extends BaseController<StockBatchDO, StockBatchCreateDTO, StockBatchUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "inventory:stock-batch";
    }

    @Override
    public List<SFunction<StockBatchDO, ?>> uniqueField() {
        return List.of(StockBatchDO::getSkuId, StockBatchDO::getBatchNo);
    }
}
