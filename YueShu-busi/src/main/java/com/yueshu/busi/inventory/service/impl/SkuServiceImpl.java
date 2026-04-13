package com.yueshu.busi.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yueshu.busi.inventory.domain.dto.CategoryAndBrandVO;
import com.yueshu.busi.inventory.domain.entity.*;
import com.yueshu.busi.inventory.domain.vo.SkuAttrValueVO;
import com.yueshu.busi.inventory.domain.vo.SkuQuery;
import com.yueshu.busi.inventory.mapper.*;
import com.yueshu.busi.inventory.service.SkuService;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.QueryWrapperBuilder;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseDO;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SkuServiceImpl extends BaseServiceImpl<SkuMapper, Sku> implements SkuService {
    @Autowired
    private StockBatchMapper stockBatchMapper;
    @Autowired
    private StockRecordMapper stockRecordMapper;
    @Autowired
    BrandMapper brandMapper;
    @Autowired
    CategoryMapper categoryMapper;
    @Autowired
    private SkuMapper skuMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private AttributeValueMapper attributeValueMapper;
    @Autowired
    private SpuAttrValueMapper spuAttrValueMapper;
    @Autowired
    private SkuAttrValueMapper skuAttrValueMapper;


    @Override
    public PageResult<SkuQuery> querySku(PageQuery<Sku> query, Long categoryId, Long brandId,
                                         Long stockQuantityBegin, Long stockQuantityEnd) {
        long pageNum = Math.max(1, query.getPageNum() == null ? 1 : query.getPageNum());
        long pageSize = Math.max(1, Math.min(query.getPageSize() == null ? 10 : query.getPageSize(), 100));

        Page<Sku> mpPage = new Page<>(pageNum, pageSize);
        QueryWrapper<Sku> wrapper = new QueryWrapper<>();
        QueryWrapperBuilder.applyConditions(wrapper, query);

        if (categoryId != null || brandId != null) {
            LambdaQueryWrapper<ProductDO> pw = new LambdaQueryWrapper<>();
            if (categoryId != null) {
                pw.eq(ProductDO::getCategoryId, categoryId);
            }
            if (brandId != null) {
                pw.eq(ProductDO::getBrandId, brandId);
            }
            List<Long> productIds = productMapper.selectList(pw).stream().map(ProductDO::getId).toList();
            if (productIds.isEmpty()) {
                PageResult<SkuQuery> empty = new PageResult<>();
                empty.setCurrent(pageNum);
                empty.setPageSize(pageSize);
                empty.setTotal(0L);
                empty.setRecords(List.of());
                return empty;
            }
            wrapper.in("product_id", productIds);
        }

        if (stockQuantityBegin != null) {
            wrapper.ge("stock_quantity", stockQuantityBegin.intValue());
        }
        if (stockQuantityEnd != null) {
            wrapper.le("stock_quantity", stockQuantityEnd.intValue());
        }

        Page<Sku> selected = skuMapper.selectPage(mpPage, wrapper);
        PageResult<Sku> page = PageResult.success(selected);
        List<Sku> records = page.getRecords();
        if (records.isEmpty()) {
            return new PageResult<SkuQuery>();
        }
        List<Long> productIds = records.stream().map(Sku::getProductId).toList();
        List<ProductDO> productList = productMapper.selectBatchIds(productIds);

        List<Long> brandIdList = productList.stream().map(ProductDO::getBrandId).toList();
        List<Long> categoryIdList = productList.stream().map(ProductDO::getCategoryId).toList();

        Map<Long, ProductDO> productMap = productList.stream().collect(Collectors.toMap(BaseDO::getId, item -> item));
        Map<Long, BrandDO> brandMap = brandMapper.selectBatchIds(brandIdList).stream().collect(Collectors.toMap(BaseDO::getId, item -> item));
        Map<Long, CategoryDO> categoryMap = categoryMapper.selectBatchIds(categoryIdList).stream().collect(Collectors.toMap(BaseDO::getId, item -> item));

        List<Long> skuIds = records.stream().map(Sku::getId).toList();
        List<SkuAttrValueVO> skuValueBySkuIds = getSkuValueBySkuIds(skuIds);

        Map<Long, String> valueMapBySkuId = skuValueBySkuIds.stream()
                .collect(Collectors.groupingBy(SkuAttrValueVO::getSkuId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparingInt(SkuAttrValueVO::getSortNo))
                                        .map(SkuAttrValueVO::getValue)
                                        .collect(Collectors.joining("/"))
                        )
                ));

        List<SkuQuery> list = records.stream().map(sku -> {
            SkuQuery skuQuery = new SkuQuery();
            BeanUtils.copyProperties(sku, skuQuery);
            ProductDO spu = productMap.get(sku.getProductId());
            skuQuery.setBrandName(brandMap.get(spu.getBrandId()).getName());
            skuQuery.setCategoryName(categoryMap.get(spu.getCategoryId()).getName());
            skuQuery.setProductName(spu.getName() + "(" + valueMapBySkuId.get(sku.getId()) + ")");
            return skuQuery;
        }).toList();
        PageResult<SkuQuery> skuPageResult = new PageResult<>();
        skuPageResult.setCurrent(page.getCurrent());
        skuPageResult.setPageSize(page.getPageSize());
        skuPageResult.setTotal(page.getTotal());
        skuPageResult.setRecords(list);
        return skuPageResult;
    }

    @Override
    public List<SpuAttrValue> getSpuValueBySpuIds(List<Long> spuIds) {
        List<SpuAttrValue> spuAttrValues = spuAttrValueMapper.selectBatchIds(spuIds);
        Map<Long, List<SpuAttrValue>> spuValueMap = spuAttrValues.stream().collect(Collectors.groupingBy(SpuAttrValue::getSpuId));
        return List.of();
    }

    @Override
    public List<SkuAttrValueVO> getSkuValueBySkuIds(List<Long> skuIds) {
        List<SkuAttrValue> skuAttrValues = skuAttrValueMapper.selectList(new LambdaQueryWrapper<SkuAttrValue>().in(SkuAttrValue::getSkuId, skuIds));
        List<Long> valueIds = skuAttrValues.stream().map(SkuAttrValue::getAttrValueId).toList();
        Map<Long, String> valueTextMap = attributeValueMapper.selectBatchIds(valueIds).stream().collect(Collectors.toMap(BaseDO::getId, AttributeValue::getValueText));

        return skuAttrValues.stream().map(item -> {
            SkuAttrValueVO skuAttrValueVO = new SkuAttrValueVO();
            BeanUtils.copyProperties(item, skuAttrValueVO);
            skuAttrValueVO.setValue(valueTextMap.get(item.getAttrValueId()));
            return skuAttrValueVO;
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindMainImage(Long skuId, Long fileRecordId) {
        Sku sku = this.getById(skuId);
        if (sku == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "SKU不存在");
        }
        sku.setMainFileRecordId(fileRecordId);
        this.updateById(sku);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStock(Long skuId, Integer changeQty, String bizType, String bizNo, String batchNo) {
        if (changeQty == null || changeQty == 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "库存变更数量不能为0");
        }
        Sku sku = this.getById(skuId);
        if (sku == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "SKU不存在");
        }
        int afterQty = sku.getStockQuantity() + changeQty;
        if (afterQty < 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "库存不足");
        }
        sku.setStockQuantity(afterQty);
        this.updateById(sku);

        Long batchId = null;
        if (batchNo != null && !batchNo.isBlank()) {
            StockBatchDO batch = stockBatchMapper.selectOne(new LambdaQueryWrapper<StockBatchDO>()
                    .eq(StockBatchDO::getSkuId, skuId)
                    .eq(StockBatchDO::getBatchNo, batchNo));
            if (batch == null) {
                batch = StockBatchDO.builder()
                        .skuId(skuId)
                        .batchNo(batchNo)
                        .quantity(0)
                        .build();
                stockBatchMapper.insert(batch);
            }
            int batchAfter = batch.getQuantity() + changeQty;
            if (batchAfter < 0) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "批次库存不足");
            }
            batch.setQuantity(batchAfter);
            stockBatchMapper.updateById(batch);
            batchId = batch.getId();
        }

        StockRecordDO record = StockRecordDO.builder()
                .skuId(skuId)
                .batchId(batchId)
                .bizType(bizType)
                .bizNo(bizNo)
                .changeQty(changeQty)
                .afterQty(afterQty)
                .build();
        stockRecordMapper.insert(record);
    }


    @Override
    public CategoryAndBrandVO getCategoryAndBrand() {
        LambdaQueryWrapper<CategoryDO> categoryWrapper = new LambdaQueryWrapper<>();
        categoryWrapper.select(CategoryDO::getId, CategoryDO::getName);
        List<CategoryDO> categoryList = categoryMapper.selectList(categoryWrapper);
        LambdaQueryWrapper<BrandDO> brandWrapper = new LambdaQueryWrapper<>();
        brandWrapper.select(BrandDO::getId, BrandDO::getName);
        List<BrandDO> brandList = brandMapper.selectList(brandWrapper);
        return new CategoryAndBrandVO(categoryList, brandList);
    }

}
