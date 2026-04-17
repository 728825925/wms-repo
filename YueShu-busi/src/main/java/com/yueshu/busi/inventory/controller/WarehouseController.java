package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.entity.WarehouseDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/warehouse")
public class WarehouseController extends BaseController<WarehouseDO, WarehouseDO, WarehouseDO> {
    @Override
    public String getPermissionPrefix() {
        return "warehouse";
    }

    @Override
    public List<SFunction<WarehouseDO, ?>> uniqueField() {
        return List.of(WarehouseDO::getCode);
    }
}

