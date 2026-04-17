package com.yueshu.busi.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yueshu.busi.inventory.domain.entity.*;
import com.yueshu.busi.inventory.domain.vo.StockRecordOrderVO;
import com.yueshu.busi.inventory.mapper.*;
import com.yueshu.busi.inventory.domain.entity.StockRecordDO;
import com.yueshu.busi.inventory.mapper.StockRecordMapper;
import com.yueshu.busi.inventory.service.StockRecordService;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import com.yueshu.core.util.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StockRecordServiceImpl extends BaseServiceImpl<StockRecordMapper, StockRecordDO> implements StockRecordService {
    @Autowired
    private InventoryOrderMapper inventoryOrderMapper;
    @Autowired
    private InventoryOrderItemMapper inventoryOrderItemMapper;
    @Autowired
    private StockBatchMapper stockBatchMapper;
    @Autowired
    private SkuMapper skuMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private LocationMapper locationMapper;
    @Autowired
    private InventoryMapper inventoryMapper;

    @Override
    public List<StockRecordOrderVO> listByOrderId(Long orderId) {
        InventoryOrderDO order = inventoryOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "库存单据不存在");
        }
        List<StockRecordDO> records = this.list(new LambdaQueryWrapper<StockRecordDO>()
                .eq(StockRecordDO::getBizNo, order.getOrderNo())
                .orderByDesc(StockRecordDO::getCreateTime)
                .orderByDesc(StockRecordDO::getId));
        if (records == null || records.isEmpty()) return Collections.emptyList();

        List<InventoryOrderItemDO> orderItems = inventoryOrderItemMapper.selectList(
                new LambdaQueryWrapper<InventoryOrderItemDO>().eq(InventoryOrderItemDO::getOrderId, orderId)
        );
        Map<String, Long> itemLocationMap = orderItems.stream()
                .collect(Collectors.toMap(
                        it -> String.valueOf(it.getSkuId()) + "#" + normalize(it.getBatchCode()),
                        InventoryOrderItemDO::getLocationId,
                        (a, b) -> a
                ));

        Set<Long> skuIds = records.stream().map(StockRecordDO::getSkuId).filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Set<Long> batchIds = records.stream().map(StockRecordDO::getBatchId).filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Map<Long, StockBatchDO> batchMap = batchIds.isEmpty() ? Map.of() : stockBatchMapper.selectBatchIds(batchIds).stream()
                .collect(Collectors.toMap(StockBatchDO::getId, it -> it, (a, b) -> a));
        Map<Long, Sku> skuMap = skuIds.isEmpty() ? Map.of() : skuMapper.selectBatchIds(skuIds).stream()
                .collect(Collectors.toMap(Sku::getId, it -> it, (a, b) -> a));
        Set<Long> productIds = skuMap.values().stream().map(Sku::getProductId).filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Map<Long, ProductDO> productMap = productIds.isEmpty() ? Map.of() : productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(ProductDO::getId, it -> it, (a, b) -> a));
        Set<Long> locationIds = itemLocationMap.values().stream().filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Map<Long, LocationDO> locationMap = locationIds.isEmpty() ? Map.of() : locationMapper.selectBatchIds(locationIds).stream()
                .collect(Collectors.toMap(LocationDO::getId, it -> it, (a, b) -> a));

        return records.stream().map(record -> {
            StockRecordOrderVO vo = new StockRecordOrderVO();
            vo.setId(record.getId());
            vo.setSkuId(record.getSkuId());
            vo.setBizType(record.getBizType());
            vo.setChangeQty(record.getChangeQty());
            vo.setAfterQty(record.getAfterQty());
            vo.setBizNo(record.getBizNo());
            vo.setCreateTime(record.getCreateTime());

            Sku sku = skuMap.get(record.getSkuId());
            if (sku != null) {
                vo.setSkuCode(sku.getSkuCode());
                vo.setBarCode(sku.getBarCode());
                vo.setSpecs(sku.getSpecs());
                ProductDO productDO = productMap.get(sku.getProductId());
                if (productDO != null) vo.setProductName(productDO.getName());
            }
            StockBatchDO batchDO = record.getBatchId() == null ? null : batchMap.get(record.getBatchId());
            String batchCode = batchDO == null ? null : batchDO.getBatchNo();
            vo.setBatchCode(batchCode);

            Long locationId = itemLocationMap.get(String.valueOf(record.getSkuId()) + "#" + normalize(batchCode));
            vo.setLocationId(locationId);
            LocationDO locationDO = locationId == null ? null : locationMap.get(locationId);
            if (locationDO != null) {
                vo.setLocationCode(locationDO.getCode());
                vo.setLocationName(locationDO.getName());
            }
            return vo;
        }).sorted(Comparator.comparing(StockRecordOrderVO::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    public PageResult<StockRecordOrderVO> pageReadable(PageQuery<StockRecordDO> query) {
        PageResult<StockRecordDO> page = PageUtils.buildPage(query, this::page);
        List<StockRecordOrderVO> records = buildReadableVO(page.getRecords());
        return PageResult.<StockRecordOrderVO>builder()
                .records(records)
                .current(page.getCurrent())
                .pageSize(page.getPageSize())
                .total(page.getTotal())
                .build();
    }

    private List<StockRecordOrderVO> buildReadableVO(List<StockRecordDO> records) {
        if (records == null || records.isEmpty()) return Collections.emptyList();
        Set<Long> skuIds = records.stream().map(StockRecordDO::getSkuId).filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Set<Long> batchIds = records.stream().map(StockRecordDO::getBatchId).filter(v -> v != null && v > 0).collect(Collectors.toSet());

        Map<Long, StockBatchDO> batchMap = batchIds.isEmpty() ? Map.of() : stockBatchMapper.selectBatchIds(batchIds).stream()
                .collect(Collectors.toMap(StockBatchDO::getId, it -> it, (a, b) -> a));
        Map<Long, Sku> skuMap = skuIds.isEmpty() ? Map.of() : skuMapper.selectBatchIds(skuIds).stream()
                .collect(Collectors.toMap(Sku::getId, it -> it, (a, b) -> a));
        Set<Long> productIds = skuMap.values().stream().map(Sku::getProductId).filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Map<Long, ProductDO> productMap = productIds.isEmpty() ? Map.of() : productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(ProductDO::getId, it -> it, (a, b) -> a));

        Set<String> batchCodes = batchMap.values().stream()
                .map(StockBatchDO::getBatchNo)
                .filter(v -> v != null && !v.isBlank())
                .collect(Collectors.toSet());
        List<InventoryDO> inventoryRows = (skuIds.isEmpty() || batchCodes.isEmpty()) ? List.of() : inventoryMapper.selectList(
                new LambdaQueryWrapper<InventoryDO>()
                        .in(InventoryDO::getSkuId, skuIds)
                        .in(InventoryDO::getBatchCode, batchCodes)
                        .orderByDesc(InventoryDO::getUpdateTime)
                        .orderByDesc(InventoryDO::getId)
        );
        Map<String, Long> skuBatchLocationMap = inventoryRows.stream()
                .collect(Collectors.toMap(
                        it -> String.valueOf(it.getSkuId()) + "#" + normalize(it.getBatchCode()),
                        InventoryDO::getLocationId,
                        (a, b) -> a
                ));
        Set<Long> locationIds = skuBatchLocationMap.values().stream().filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Map<Long, LocationDO> locationMap = locationIds.isEmpty() ? Map.of() : locationMapper.selectBatchIds(locationIds).stream()
                .collect(Collectors.toMap(LocationDO::getId, it -> it, (a, b) -> a));

        return records.stream().map(record -> {
            StockRecordOrderVO vo = new StockRecordOrderVO();
            vo.setId(record.getId());
            vo.setSkuId(record.getSkuId());
            vo.setBizType(record.getBizType());
            vo.setChangeQty(record.getChangeQty());
            vo.setAfterQty(record.getAfterQty());
            vo.setBizNo(record.getBizNo());
            vo.setCreateTime(record.getCreateTime());

            Sku sku = skuMap.get(record.getSkuId());
            if (sku != null) {
                vo.setSkuCode(sku.getSkuCode());
                vo.setBarCode(sku.getBarCode());
                vo.setSpecs(sku.getSpecs());
                ProductDO productDO = productMap.get(sku.getProductId());
                if (productDO != null) vo.setProductName(productDO.getName());
            }

            StockBatchDO batchDO = record.getBatchId() == null ? null : batchMap.get(record.getBatchId());
            String batchCode = batchDO == null ? null : batchDO.getBatchNo();
            vo.setBatchCode(batchCode);

            Long locationId = skuBatchLocationMap.get(String.valueOf(record.getSkuId()) + "#" + normalize(batchCode));
            vo.setLocationId(locationId);
            LocationDO locationDO = locationId == null ? null : locationMap.get(locationId);
            if (locationDO != null) {
                vo.setLocationCode(locationDO.getCode());
                vo.setLocationName(locationDO.getName());
            }
            return vo;
        }).toList();
    }

    private String normalize(String value) {
        if (value == null) return "";
        return value.trim();
    }
}
