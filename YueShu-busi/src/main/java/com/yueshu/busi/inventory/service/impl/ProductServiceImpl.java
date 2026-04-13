package com.yueshu.busi.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.busi.inventory.domain.dto.AttributeValueCreateDTO;
import com.yueshu.busi.inventory.domain.dto.ProductCreateDTO;
import com.yueshu.busi.inventory.domain.dto.sku.OneKeyGenerateSku;
import com.yueshu.busi.inventory.domain.entity.*;
import com.yueshu.busi.inventory.mapper.*;
import com.yueshu.busi.inventory.service.ProductService;
import com.yueshu.busi.inventory.utils.SkuCodeGenerate;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl extends BaseServiceImpl<ProductMapper, ProductDO> implements ProductService {
    @Autowired
    private AttributeMapper attrMapper;
    @Autowired
    private AttributeValueMapper valueMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private SkuMapper skuMapper;
    @Autowired
    private SpuAttrValueMapper spuAttrValueMapper;
    @Autowired
    private SkuAttrValueMapper skuAttrValueMapper;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void oneKeyGenerateSpuAndSku(OneKeyGenerateSku oneKeyGenerateSku) {
        ProductCreateDTO spu = oneKeyGenerateSku.getSpu();
        List<AttributeValueCreateDTO> spuAttrValue = oneKeyGenerateSku.getSpuAttrValue();

        // 创建spu
        ProductDO product = new ProductDO();
        BeanUtils.copyProperties(spu, product);
        productMapper.insert(product);
        Long productId = product.getId();
        // 创建
        List<AttributeValue> spuValueList = spuAttrValue.stream().map(item -> {
            AttributeValue attrValue = new AttributeValue();
            attrValue.setAttrId(item.getAttrId());
            attrValue.setValueText(item.getValueText());
            attrValue.setSortNo(item.getSortNo());
            return attrValue;
        }).toList();

        List<SpuAttrValue> spuAttrValues = new ArrayList<>();
        spuValueList.forEach(item -> {
            AttributeValue attributeValue = valueMapper.selectOne(new LambdaQueryWrapper<AttributeValue>()
                    .eq(AttributeValue::getAttrId, item.getAttrId())
                    .eq(AttributeValue::getValueText, item.getValueText())
            );
            if (attributeValue != null) {
                spuAttrValues.add(new SpuAttrValue(productId, attributeValue.getAttrId(), attributeValue.getId(),attributeValue.getSortNo()));
            } else {
                valueMapper.insert(item);
                spuAttrValues.add(new SpuAttrValue(productId, item.getAttrId(), item.getId(),item.getSortNo()));
            }
        });
        spuAttrValueMapper.insert(spuAttrValues);

        // 创建sku
        List<SkuAttrValue> skuAttrValueList = new ArrayList<>();
        oneKeyGenerateSku.getSku().forEach(item -> {
            Sku sku = new Sku();
            BeanUtils.copyProperties(item, sku);
            sku.setProductId(productId);
            sku.setSkuCode(SkuCodeGenerate.generateSkuCode());
            skuMapper.insert(sku);

            List<OneKeyGenerateSku.SkuAttrValueCreateDTO> skuAttrValue = item.getSkuAttrValue();
            List<SkuAttrValue> list = skuAttrValue.stream().map(
                            attributeValue -> new SkuAttrValue(sku.getId(), attributeValue.getAttrId(), attributeValue.getAttrValueId(), attributeValue.getSortNo()))
                    .toList();
            skuAttrValueList.addAll(list);
        });
        skuAttrValueMapper.insert(skuAttrValueList);
    }
}
