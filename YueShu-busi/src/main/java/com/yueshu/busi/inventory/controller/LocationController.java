package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.entity.LocationDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/location")
public class LocationController extends BaseController<LocationDO, LocationDO, LocationDO> {
    @Override
    public String getPermissionPrefix() {
        return "warehouse";
    }

    @Override
    public List<SFunction<LocationDO, ?>> uniqueField() {
        return List.of(LocationDO::getWarehouseId, LocationDO::getCode,LocationDO::getName);
    }
}

