package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.SkuUnitCreateDTO;
import com.yueshu.busi.inventory.domain.dto.SkuUnitUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.SkuUnitDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/sku-unit")
public class SkuUnitController extends BaseController<SkuUnitDO, SkuUnitCreateDTO, SkuUnitUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "inventory:sku-unit";
    }

    @Override
    public List<SFunction<SkuUnitDO, ?>> uniqueField() {
        return List.of(SkuUnitDO::getSkuId, SkuUnitDO::getUnitName);
    }
}
