package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.AttributeCreateDTO;
import com.yueshu.busi.inventory.domain.dto.AttributeUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.Attribute;
import com.yueshu.busi.inventory.service.AttributeService;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/product-attr")
public class ProductAttributeController extends BaseController<Attribute, AttributeCreateDTO, AttributeUpdateDTO> {
    @Autowired
    private AttributeService attributeService;

    @Override
    public String getPermissionPrefix() {
        return "inventory:product-attr";
    }

    @Override
    public List<SFunction<Attribute, ?>> uniqueField() {
        return List.of(
                Attribute::getAttrName
        );
    }
}
