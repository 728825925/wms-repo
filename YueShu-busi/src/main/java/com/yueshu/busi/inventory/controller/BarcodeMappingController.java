package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.entity.BarcodeMappingDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/barcode-mapping")
public class BarcodeMappingController extends BaseController<BarcodeMappingDO, BarcodeMappingDO, BarcodeMappingDO> {
    @Override
    public String getPermissionPrefix() {
        return "inventory";
    }

    @Override
    public List<SFunction<BarcodeMappingDO, ?>> uniqueField() {
        return List.of(BarcodeMappingDO::getBarcode);
    }
}

