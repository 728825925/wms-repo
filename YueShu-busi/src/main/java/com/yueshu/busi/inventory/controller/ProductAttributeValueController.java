package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.AttributeValueCreateDTO;
import com.yueshu.busi.inventory.domain.dto.AttributeValueUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.AttributeValue;
import com.yueshu.busi.inventory.service.AttributeValueService;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/product-attr-value")
public class ProductAttributeValueController extends BaseController<AttributeValue, AttributeValueCreateDTO, AttributeValueUpdateDTO> {
    @Autowired
    private AttributeValueService attributeValueService;

    @Override
    public String getPermissionPrefix() {
        return "inventory:product-attr";
    }

    @Override
    public List<SFunction<AttributeValue, ?>> uniqueField() {
        return List.of(AttributeValue::getAttrId, AttributeValue::getValueText);
    }

    @GetMapping("/by-attr")
    @Operation(summary = "按规格项查询规格值")
    public Result<List<AttributeValue>> byAttr(@RequestParam("attrId") Long attrId) {
        return Result.success(attributeValueService.listByAttrId(attrId));
    }
}
