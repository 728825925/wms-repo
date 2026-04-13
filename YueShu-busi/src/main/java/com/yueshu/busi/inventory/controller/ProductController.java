package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.ProductCreateDTO;
import com.yueshu.busi.inventory.domain.dto.ProductUpdateDTO;
import com.yueshu.busi.inventory.domain.dto.sku.OneKeyGenerateSku;
import com.yueshu.busi.inventory.domain.entity.ProductDO;
import com.yueshu.busi.inventory.service.ProductService;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/product")
public class ProductController extends BaseController<ProductDO, ProductCreateDTO, ProductUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "inventory:product";
    }

    @Override
    public List<SFunction<ProductDO, ?>> uniqueField() {
        return List.of(ProductDO::getBrandId);
    }

    @Autowired
    private ProductService productService;


    @PostMapping("/oneKeyGenerateSpuAndSku")
    @Operation(summary = "一键生成spu sku")
    public Result<Void> oneKeyGenerateSpuAndSku(@RequestBody OneKeyGenerateSku oneKeyGenerateSku) {
        productService.oneKeyGenerateSpuAndSku(oneKeyGenerateSku);
        return Result.success();
    }
}

