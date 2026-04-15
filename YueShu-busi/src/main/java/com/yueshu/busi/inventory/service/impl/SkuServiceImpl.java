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
import com.yueshu.core.rustfs.RustFSStorageService;
import com.yueshu.core.rustfs.SysFileRecord;
import com.yueshu.core.rustfs.SysFileRecordService;
import com.yueshu.core.system.domain.base.BaseDO;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    @Autowired
    private AttributeMapper attributeMapper;
    @Autowired
    private SysFileRecordService sysFileRecordService;
    @Autowired
    private RustFSStorageService rustFSStorageService;


    @Override
    public PageResult<SkuQuery> querySku(PageQuery<Sku> query,
                                         Long categoryId,
                                         List<Long> brandIds,
                                         String productName,
                                         String barCode,
                                         Long stockQuantityBegin,
                                         Long stockQuantityEnd) {
        long pageNum = Math.max(1, query.getPageNum() == null ? 1 : query.getPageNum());
        long pageSize = Math.max(1, Math.min(query.getPageSize() == null ? 10 : query.getPageSize(), 100));

        Page<Sku> mpPage = new Page<>(pageNum, pageSize);
        QueryWrapper<Sku> wrapper = new QueryWrapper<>();
        // body 的 query 前端将传空（只保留分页字段），这里仍允许未来扩展 sku 表字段条件
        QueryWrapperBuilder.applyConditions(wrapper, query);

        // sku 表字段：条码
        if (barCode != null && !barCode.trim().isEmpty()) {
            wrapper.like("bar_code", barCode.trim());
        }

        // 商品维度筛选：分类 / 品牌多选 / 商品名称
        boolean hasProductFilter =
                categoryId != null ||
                        (brandIds != null && !brandIds.isEmpty()) ||
                        (productName != null && !productName.trim().isEmpty());

        if (hasProductFilter) {
            LambdaQueryWrapper<ProductDO> pw = new LambdaQueryWrapper<>();
            if (categoryId != null) {
                pw.eq(ProductDO::getCategoryId, categoryId);
            }
            if (brandIds != null && !brandIds.isEmpty()) {
                pw.in(ProductDO::getBrandId, brandIds);
            }
            if (productName != null && !productName.trim().isEmpty()) {
                pw.like(ProductDO::getName, productName.trim());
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
        List<SkuAttrValue> skuAttrValues = skuAttrValueMapper.selectList(
                new LambdaQueryWrapper<SkuAttrValue>().in(SkuAttrValue::getSkuId, skuIds)
        );
        List<SpuAttrValue> spuAttrValues = spuAttrValueMapper.selectList(
                new LambdaQueryWrapper<SpuAttrValue>().in(SpuAttrValue::getSpuId, productIds)
        );
        Set<Long> mergedAttrValueIds = new LinkedHashSet<>();
        skuAttrValues.stream().map(SkuAttrValue::getAttrValueId).filter(id -> id != null && id > 0).forEach(mergedAttrValueIds::add);
        spuAttrValues.stream().map(SpuAttrValue::getAttrValueId).filter(id -> id != null && id > 0).forEach(mergedAttrValueIds::add);
        Map<Long, String> valueTextMap = mergedAttrValueIds.isEmpty()
                ? Map.of()
                : attributeValueMapper.selectBatchIds(mergedAttrValueIds).stream()
                .collect(Collectors.toMap(BaseDO::getId, AttributeValue::getValueText, (left, right) -> left));
        Set<Long> spuAttrIds = spuAttrValues.stream()
                .map(SpuAttrValue::getAttrId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        Map<Long, String> attrNameMap = spuAttrIds.isEmpty()
                ? Map.of()
                : attributeMapper.selectBatchIds(spuAttrIds).stream()
                .collect(Collectors.toMap(BaseDO::getId, Attribute::getAttrName, (left, right) -> left));

        Map<Long, String> valueMapBySkuId = skuAttrValues.stream()
                .collect(Collectors.groupingBy(
                        SkuAttrValue::getSkuId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparingInt(item -> item.getSortNo() == null ? 0 : item.getSortNo()))
                                        .map(item -> valueTextMap.get(item.getAttrValueId()))
                                        .filter(value -> value != null && !value.isBlank())
                                        .collect(Collectors.joining("/"))
                        )
                ));
        Map<Long, String> spuValueMapByProductId = spuAttrValues.stream()
                .collect(Collectors.groupingBy(
                        SpuAttrValue::getSpuId,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> list.stream()
                                        .sorted(Comparator.comparingInt(item -> item.getSortNo() == null ? 0 : item.getSortNo()))
                                        .map(item -> {
                                            String value = valueTextMap.get(item.getAttrValueId());
                                            if (value == null || value.isBlank()) {
                                                return null;
                                            }
                                            String attrName = attrNameMap.get(item.getAttrId());
                                            if (attrName == null || attrName.isBlank()) {
                                                return value;
                                            }
                                            return attrName + ":" + value;
                                        })
                                        .filter(value -> value != null && !value.isBlank())
                                        .collect(Collectors.joining("\n"))
                        )
                ));
        List<String> mainImagePaths = records.stream()
                .map(Sku::getMainImageUrl)
                .filter(path -> path != null && !path.isBlank())
                .distinct()
                .toList();
        Map<String, String> mainImageUrlMap = rustFSStorageService.batchGetPreviewUrlByFilePaths(mainImagePaths);

        List<SkuQuery> list = records.stream().map(sku -> {
            SkuQuery skuQuery = new SkuQuery();
            BeanUtils.copyProperties(sku, skuQuery);
            ProductDO spu = productMap.get(sku.getProductId());
            if (spu != null) {
                BrandDO brandDO = brandMap.get(spu.getBrandId());
                CategoryDO categoryDO = categoryMap.get(spu.getCategoryId());
                skuQuery.setBrandName(brandDO == null ? null : brandDO.getName());
                skuQuery.setCategoryName(categoryDO == null ? null : categoryDO.getName());
                skuQuery.setProductName(spu.getName());
            }
            skuQuery.setSpecs(valueMapBySkuId.get(sku.getId()));
            skuQuery.setSpuValue(spuValueMapByProductId.get(sku.getProductId()));
            skuQuery.setMainPicturePath(mainImageUrlMap.get(sku.getMainImageUrl()));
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
    public void batchDeleteCascade(List<Long> skuIds) {
        if (skuIds == null || skuIds.isEmpty()) return;
        List<Long> validSkuIds = skuIds.stream()
                .filter(id -> id != null && id > 0)
                .distinct()
                .toList();
        if (validSkuIds.isEmpty()) return;

        List<Sku> skuList = skuMapper.selectBatchIds(validSkuIds);
        if (skuList == null || skuList.isEmpty()) return;

        List<Long> existingSkuIds = skuList.stream()
                .map(Sku::getId)
                .filter(id -> id != null && id > 0)
                .toList();
        if (existingSkuIds.isEmpty()) return;

        List<Long> affectedProductIds = skuList.stream()
                .map(Sku::getProductId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .toList();
        List<Long> mainFileRecordIds = skuList.stream()
                .map(Sku::getMainFileRecordId)
                .filter(id -> id != null && id > 0)
                .distinct()
                .toList();
        List<String> skuMainImagePaths = skuList.stream()
                .map(Sku::getMainImageUrl)
                .filter(path -> path != null && !path.isBlank())
                .distinct()
                .toList();

        skuAttrValueMapper.delete(new LambdaQueryWrapper<SkuAttrValue>().in(SkuAttrValue::getSkuId, existingSkuIds));
        skuMapper.deleteBatchIds(existingSkuIds);
        // 同步清理 SKU 主图（RustFS 对象 + 文件记录）
        if (!mainFileRecordIds.isEmpty()) {
            List<SysFileRecord> fileRecords = sysFileRecordService.listByIds(mainFileRecordIds);
            for (SysFileRecord fileRecord : fileRecords) {
                if (fileRecord == null) continue;
                rustFSStorageService.deleteObject(fileRecord.getFilePath());
                sysFileRecordService.deleteById(fileRecord.getId());
            }
        } else {
            // 兼容无 fileRecordId 但仍有历史 mainImageUrl 的场景
            for (String filePath : skuMainImagePaths) {
                rustFSStorageService.deleteObject(filePath);
            }
        }

        if (affectedProductIds.isEmpty()) return;

        List<Sku> remainSkus = skuMapper.selectList(
                new LambdaQueryWrapper<Sku>().in(Sku::getProductId, affectedProductIds)
        );
        Set<Long> remainProductIds = remainSkus.stream()
                .map(Sku::getProductId)
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toSet());

        List<Long> shouldDeleteProductIds = affectedProductIds.stream()
                .filter(pid -> !remainProductIds.contains(pid))
                .toList();
        if (shouldDeleteProductIds.isEmpty()) return;

        spuAttrValueMapper.delete(new LambdaQueryWrapper<SpuAttrValue>().in(SpuAttrValue::getSpuId, shouldDeleteProductIds));
        productMapper.deleteBatchIds(shouldDeleteProductIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindMainImage(Long skuId, Long fileRecordId) {
        Sku sku = this.getById(skuId);
        if (sku == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "SKU不存在");
        }
        SysFileRecord newRecord = null;
        if (fileRecordId != null && fileRecordId > 0) {
            newRecord = sysFileRecordService.getById(fileRecordId);
            if (newRecord == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "主图文件不存在");
            }
        }
        // 替换主图：存在旧主图时先删桶对象，再删记录
        Long oldFileRecordId = sku.getMainFileRecordId();
        if (oldFileRecordId != null && oldFileRecordId > 0 && !oldFileRecordId.equals(fileRecordId)) {
            SysFileRecord oldRecord = sysFileRecordService.getById(oldFileRecordId);
            if (oldRecord != null) {
                rustFSStorageService.deleteObject(oldRecord.getFilePath());
                sysFileRecordService.deleteById(oldFileRecordId);
            }
        }
        sku.setMainFileRecordId(fileRecordId);
        sku.setMainImageUrl(newRecord == null ? null : newRecord.getFilePath());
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
