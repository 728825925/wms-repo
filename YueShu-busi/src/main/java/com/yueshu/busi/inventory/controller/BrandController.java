package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.BrandCreateDTO;
import com.yueshu.busi.inventory.domain.dto.BrandUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.BrandDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/brand")
public class BrandController extends BaseController<BrandDO, BrandCreateDTO, BrandUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "inventory:product";
    }

    @Override
    public List<SFunction<BrandDO, ?>> uniqueField() {
        return List.of(BrandDO::getBrandCode);
    }
}
