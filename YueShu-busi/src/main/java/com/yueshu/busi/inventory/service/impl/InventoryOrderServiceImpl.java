package com.yueshu.busi.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.busi.inventory.domain.dto.*;
import com.yueshu.busi.inventory.domain.entity.InventoryOrderDO;
import com.yueshu.busi.inventory.domain.entity.InventoryOrderItemDO;
import com.yueshu.busi.inventory.domain.entity.LocationDO;
import com.yueshu.busi.inventory.domain.entity.OrderPriceAuditDO;
import com.yueshu.busi.inventory.domain.entity.ProductDO;
import com.yueshu.busi.inventory.domain.entity.Sku;
import com.yueshu.busi.inventory.domain.entity.StockBatchDO;
import com.yueshu.busi.inventory.domain.vo.InventoryBatchRecommendVO;
import com.yueshu.busi.inventory.domain.vo.InventoryOrderDetailVO;
import com.yueshu.busi.inventory.domain.vo.InventoryOrderItemVO;
import com.yueshu.busi.inventory.domain.vo.PricingQuoteVO;
import com.yueshu.busi.inventory.enumclass.InventoryOrderStatus;
import com.yueshu.busi.inventory.enumclass.InventoryOrderType;
import com.yueshu.busi.inventory.enumclass.PriceSource;
import com.yueshu.busi.inventory.mapper.InventoryOrderItemMapper;
import com.yueshu.busi.inventory.mapper.InventoryOrderMapper;
import com.yueshu.busi.inventory.mapper.LocationMapper;
import com.yueshu.busi.inventory.mapper.OrderPriceAuditMapper;
import com.yueshu.busi.inventory.mapper.ProductMapper;
import com.yueshu.busi.inventory.mapper.SkuMapper;
import com.yueshu.busi.inventory.mapper.StockBatchMapper;
import com.yueshu.busi.inventory.service.InventoryOrderService;
import com.yueshu.busi.inventory.service.InventoryService;
import com.yueshu.busi.inventory.service.PricingEngineService;
import com.yueshu.busi.inventory.service.support.InventoryOrderStateMachine;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.context.UserContext;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class InventoryOrderServiceImpl extends BaseServiceImpl<InventoryOrderMapper, InventoryOrderDO> implements InventoryOrderService {
    @Autowired
    private InventoryOrderItemMapper inventoryOrderItemMapper;
    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private SkuMapper skuMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private LocationMapper locationMapper;
    @Autowired
    private StockBatchMapper stockBatchMapper;
    @Autowired
    private OrderPriceAuditMapper orderPriceAuditMapper;
    @Autowired
    private PricingEngineService pricingEngineService;
    @Autowired
    private RedissonClient redissonClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(InventoryOrderCreateDTO dto) {
        validateOrderDirection(dto.getOrderType(), dto.getItems());
        String orderNo = generateOrderNo(dto.getOrderType());
        InventoryOrderDO order = InventoryOrderDO.builder()
                .orderNo(orderNo)
                .orderType(dto.getOrderType())
                .orderStatus(InventoryOrderStatus.DRAFT)
                .warehouseId(dto.getWarehouseId())
                .settlementType(dto.getSettlementType())
                .bizNo(resolveBizNo(dto.getBizNo()))
                .totalAmount(BigDecimal.ZERO)
                .totalCostAmount(BigDecimal.ZERO)
                .priceSpecialApproveRequired(false)
                .build();
        order.setCustomerId(dto.getCustomerId());
        order.setRemark(dto.getRemark());
        this.save(order);

        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal totalCostAmount = BigDecimal.ZERO;
        boolean priceSpecialApproveRequired = false;

        for (InventoryOrderItemCreateDTO item : dto.getItems()) {
            if (isOutboundType(dto.getOrderType())) {
                // 出库：如果指定/推荐批次不足，则自动拆分到多个批次
                int requiredAbs = Math.abs(item.getChangeQty() == null ? 0 : item.getChangeQty());
                if (requiredAbs <= 0) {
                    continue;
                }

                Long skuId = item.getSkuId();
                Long locationId = item.getLocationId();
                String providedBatchCode = item.getBatchCode();
                providedBatchCode = providedBatchCode == null ? null : providedBatchCode.trim();
                if (providedBatchCode != null && providedBatchCode.isBlank()) {
                    providedBatchCode = null;
                }

                Sku sku = skuMapper.selectById(skuId);
                BigDecimal unitPrice = normalizeMoney(item.getUnitPrice());
                String priceSource = PriceSource.MANUAL.getValue();
                Long matchedRuleId = null;
                if (unitPrice == null) {
                    PricingQuoteVO quote = pricingEngineService.quote(buildPricingQuoteDTO(dto.getOrderType(), dto.getCustomerId(), dto.getSettlementType(), item));
                    unitPrice = normalizeMoney(quote.getUnitPrice());
                    priceSource = quote.getPriceSource();
                    matchedRuleId = quote.getMatchedRuleId();
                }
                if (unitPrice == null) unitPrice = BigDecimal.ZERO;

                if (providedBatchCode != null) {
                    Integer availableProvided = inventoryService.getAvailableOutboundBatchQty(
                            skuId,
                            dto.getWarehouseId(),
                            locationId,
                            providedBatchCode
                    );
                    if (availableProvided != null && availableProvided >= requiredAbs) {
                        BigDecimal unitCost = resolveOutboundUnitCost(skuId, providedBatchCode, normalizeMoney(item.getUnitCost()), sku);
                        BigDecimal amount = calcAmount(requiredAbs, unitPrice);
                        BigDecimal costAmount = calcAmount(requiredAbs, unitCost);
                        InventoryOrderItemDO row = InventoryOrderItemDO.builder()
                                .orderId(order.getId())
                                .skuId(skuId)
                                .locationId(locationId)
                                .changeQty(item.getChangeQty())
                                .batchCode(providedBatchCode)
                                .unitPrice(unitPrice)
                                .amount(amount)
                                .unitCost(unitCost)
                                .costAmount(costAmount)
                                .priceSource(priceSource)
                                .matchedRuleId(matchedRuleId)
                                .build();
                        inventoryOrderItemMapper.insert(row);
                        if (unitPrice.compareTo(unitCost) < 0) {
                            priceSpecialApproveRequired = true;
                            insertPriceAudit(order, row, dto.getCustomerId(), unitPrice, unitCost);
                        }

                        totalAmount = totalAmount.add(amount);
                        totalCostAmount = totalCostAmount.add(costAmount);
                        continue;
                    }
                }

                // 按 FIFO/FEFO 推荐多个批次，直到覆盖 requiredAbs
                InventoryBatchRecommendDTO recommendDTO = buildRecommendDTO(
                        skuId,
                        dto.getWarehouseId(),
                        locationId,
                        item.getChangeQty(),
                        "FIFO"
                );
                List<InventoryBatchRecommendVO> batches = inventoryService.recommendOutboundBatches(recommendDTO);

                Map<String, BigDecimal> batchUnitCostMap = resolveBatchUnitCostMap(skuId, batches);

                int remaining = requiredAbs;
                for (InventoryBatchRecommendVO batch : batches) {
                    if (remaining <= 0) break;
                    int available = batch.getAvailableQty() == null ? 0 : batch.getAvailableQty();
                    if (available <= 0) continue;

                    int take = Math.min(remaining, available);
                    BigDecimal unitCost = resolveOutboundUnitCost(
                            skuId,
                            batch.getBatchCode(),
                            normalizeMoney(item.getUnitCost()),
                            sku,
                            batchUnitCostMap
                    );
                    BigDecimal amount = calcAmount(take, unitPrice);
                    BigDecimal costAmount = calcAmount(take, unitCost);
                    InventoryOrderItemDO row = InventoryOrderItemDO.builder()
                            .orderId(order.getId())
                            .skuId(skuId)
                            .locationId(locationId)
                            .changeQty(-take) // 出库明细库存变化量固定为负数
                            .batchCode(batch.getBatchCode())
                            .unitPrice(unitPrice)
                            .amount(amount)
                            .unitCost(unitCost)
                            .costAmount(costAmount)
                            .priceSource(priceSource)
                            .matchedRuleId(matchedRuleId)
                            .build();
                    inventoryOrderItemMapper.insert(row);
                    if (unitPrice.compareTo(unitCost) < 0) {
                        priceSpecialApproveRequired = true;
                        insertPriceAudit(order, row, dto.getCustomerId(), unitPrice, unitCost);
                    }

                    totalAmount = totalAmount.add(amount);
                    totalCostAmount = totalCostAmount.add(costAmount);
                    remaining -= take;
                }

                if (remaining > 0) {
                    throw new BusinessException(ResultCode.VALIDATE_FAILED, "推荐批次数量不足，请拆分出库或调整策略");
                }
            } else {
                // 入库：沿用原批次号生成/推荐逻辑（PC/RT 自动生成，其他类型沿用传入值）
                String resolvedBatchCode = resolveBatchCode(
                        dto.getOrderType(),
                        dto.getWarehouseId(),
                        item.getSkuId(),
                        item.getLocationId(),
                        item.getChangeQty(),
                        item.getBatchCode()
                );
                Sku sku = skuMapper.selectById(item.getSkuId());
                BigDecimal unitPrice = normalizeMoney(item.getUnitPrice());
                String priceSource = PriceSource.MANUAL.getValue();
                Long matchedRuleId = null;
                if (unitPrice == null) unitPrice = normalizeMoney(sku == null ? null : sku.getCostPrice());
                if (item.getUnitPrice() == null) {
                    PricingQuoteVO quote = pricingEngineService.quote(buildPricingQuoteDTO(dto.getOrderType(), dto.getCustomerId(), dto.getSettlementType(), item));
                    unitPrice = normalizeMoney(quote.getUnitPrice());
                    priceSource = quote.getPriceSource();
                    matchedRuleId = quote.getMatchedRuleId();
                }
                if (unitPrice == null) unitPrice = BigDecimal.ZERO;
                BigDecimal unitCost = normalizeMoney(item.getUnitCost());
                if (unitCost == null) unitCost = unitPrice;
                BigDecimal amount = calcAmount(Math.abs(item.getChangeQty()), unitPrice);
                BigDecimal costAmount = calcAmount(Math.abs(item.getChangeQty()), unitCost);
                InventoryOrderItemDO row = InventoryOrderItemDO.builder()
                        .orderId(order.getId())
                        .skuId(item.getSkuId())
                        .locationId(item.getLocationId())
                        .changeQty(item.getChangeQty())
                        .batchCode(resolvedBatchCode)
                        .unitPrice(unitPrice)
                        .amount(amount)
                        .unitCost(unitCost)
                        .costAmount(costAmount)
                        .priceSource(priceSource)
                        .matchedRuleId(matchedRuleId)
                        .build();
                inventoryOrderItemMapper.insert(row);
                if (unitPrice.compareTo(unitCost) < 0) {
                    priceSpecialApproveRequired = true;
                    insertPriceAudit(order, row, dto.getCustomerId(), unitPrice, unitCost);
                }

                totalAmount = totalAmount.add(amount);
                totalCostAmount = totalCostAmount.add(costAmount);
            }
        }

        order.setTotalAmount(totalAmount);
        order.setTotalCostAmount(totalCostAmount);
        order.setPriceSpecialApproveRequired(priceSpecialApproveRequired);
        this.updateById(order);
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Long> createExchange(InventoryOrderExchangeCreateDTO dto) {
        if (dto == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "换货参数不能为空");
        }
        if (dto.getWarehouseId() == null) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "请选择仓库");
        }
        if (dto.getItemsIn() == null || dto.getItemsIn().isEmpty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "请至少添加一条旧货入库明细");
        }
        if (dto.getItemsOut() == null || dto.getItemsOut().isEmpty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "请至少添加一条新货出库明细");
        }

        // 旧货入库：EXCHANGE_IN（changeQty 必须为正数）
        InventoryOrderCreateDTO returnInDto = new InventoryOrderCreateDTO();
        returnInDto.setOrderType(InventoryOrderType.EXCHANGE_IN);
        returnInDto.setWarehouseId(dto.getWarehouseId());
        returnInDto.setCustomerId(dto.getCustomerId());
        returnInDto.setSettlementType(dto.getSettlementType());
        returnInDto.setBizNo(null); // 不走外部来源号
        returnInDto.setRemark(dto.getRemark());
        returnInDto.setItems(dto.getItemsIn().stream().map(it -> {
            InventoryOrderItemCreateDTO row = new InventoryOrderItemCreateDTO();
            row.setSkuId(it.getSkuId());
            row.setLocationId(it.getLocationId());
            row.setChangeQty(Math.abs(it.getChangeQty()));
            // EXCHANGE_IN：batchCode 为空时允许系统自动生成
            row.setBatchCode(null);
            row.setUnitPrice(it.getUnitPrice());
            row.setUnitCost(it.getUnitCost());
            return row;
        }).toList());

        Long returnInOrderId = createOrder(returnInDto);

        // 新货出库：EXCHANGE_OUT（changeQty 必须为负数）
        InventoryOrderCreateDTO saleOutDto = new InventoryOrderCreateDTO();
        saleOutDto.setOrderType(InventoryOrderType.EXCHANGE_OUT);
        saleOutDto.setWarehouseId(dto.getWarehouseId());
        saleOutDto.setCustomerId(dto.getCustomerId());
        saleOutDto.setSettlementType(dto.getSettlementType());
        saleOutDto.setBizNo(null); // 不走外部来源号
        saleOutDto.setRemark(dto.getRemark());
        saleOutDto.setItems(dto.getItemsOut().stream().map(it -> {
            InventoryOrderItemCreateDTO row = new InventoryOrderItemCreateDTO();
            row.setSkuId(it.getSkuId());
            row.setLocationId(it.getLocationId());
            row.setChangeQty(-Math.abs(it.getChangeQty()));
            String batchCode = it.getBatchCode();
            if (batchCode != null && !batchCode.trim().isEmpty()) {
                row.setBatchCode(batchCode.trim());
            } else {
                row.setBatchCode(null); // EXCHANGE_OUT：batchCode 为空时允许系统推荐
            }
            row.setUnitPrice(it.getUnitPrice());
            row.setUnitCost(it.getUnitCost());
            return row;
        }).toList());

        Long saleOutOrderId = createOrder(saleOutDto);

        // 创建后直接提交（两张子单均为自动审批类型）
        InventoryOrderSubmitDTO submitDto1 = new InventoryOrderSubmitDTO();
        submitDto1.setOrderId(returnInOrderId);
        submit(submitDto1);

        InventoryOrderSubmitDTO submitDto2 = new InventoryOrderSubmitDTO();
        submitDto2.setOrderId(saleOutOrderId);
        submit(submitDto2);

        return Map.of("returnInOrderId", returnInOrderId, "saleOutOrderId", saleOutOrderId);
    }

    @Override
    public InventoryOrderDetailVO detail(Long orderId) {
        InventoryOrderDO order = requireOrder(orderId);
        InventoryOrderDetailVO vo = new InventoryOrderDetailVO();
        vo.setOrder(order);
        vo.setItems(items(orderId));
        return vo;
    }

    @Override
    public List<InventoryOrderItemVO> items(Long orderId) {
        requireOrder(orderId);
        List<InventoryOrderItemDO> rows = inventoryOrderItemMapper.selectList(
                new LambdaQueryWrapper<InventoryOrderItemDO>().eq(InventoryOrderItemDO::getOrderId, orderId)
        );
        if (rows == null || rows.isEmpty()) return Collections.emptyList();

        Set<Long> skuIds = rows.stream().map(InventoryOrderItemDO::getSkuId).filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Set<Long> locationIds = rows.stream().map(InventoryOrderItemDO::getLocationId).filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Map<Long, Sku> skuMap = skuIds.isEmpty() ? Map.of() : skuMapper.selectBatchIds(skuIds).stream()
                .collect(Collectors.toMap(Sku::getId, it -> it, (a, b) -> a));
        Set<Long> productIds = skuMap.values().stream().map(Sku::getProductId).filter(v -> v != null && v > 0).collect(Collectors.toSet());
        Map<Long, ProductDO> productMap = productIds.isEmpty() ? Map.of() : productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(ProductDO::getId, it -> it, (a, b) -> a));
        Map<Long, LocationDO> locationMap = locationIds.isEmpty() ? Map.of() : locationMapper.selectBatchIds(locationIds).stream()
                .collect(Collectors.toMap(LocationDO::getId, it -> it, (a, b) -> a));

        return rows.stream().map(row -> {
            InventoryOrderItemVO itemVO = new InventoryOrderItemVO();
            BeanUtils.copyProperties(row, itemVO);
            Sku sku = skuMap.get(row.getSkuId());
            if (sku != null) {
                itemVO.setSkuCode(sku.getSkuCode());
                ProductDO productDO = productMap.get(sku.getProductId());
                if (productDO != null) {
                    itemVO.setProductName(productDO.getName());
                }
            }
            LocationDO locationDO = locationMap.get(row.getLocationId());
            if (locationDO != null) {
                itemVO.setLocationCode(locationDO.getCode());
                itemVO.setLocationName(locationDO.getName());
            }
            return itemVO;
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(InventoryOrderSubmitDTO dto) {
        withOrderActionLock(dto.getOrderId(), "submit", () -> {
            InventoryOrderDO order = requireOrder(dto.getOrderId());
            List<InventoryOrderItemDO> items = listOrderItems(order.getId());
            if (isOutboundType(order.getOrderType())) {
                lockOutboundOrderItems(order, items);
            }
            InventoryOrderStatus next = Boolean.TRUE.equals(order.getPriceSpecialApproveRequired())
                    ? InventoryOrderStatus.PENDING_APPROVAL
                    : InventoryOrderStateMachine.onSubmit(order.getOrderStatus(), order.getOrderType());
            order.setOrderStatus(next);
            if (next == InventoryOrderStatus.APPROVED) {
                order.setOrderStatus(InventoryOrderStatus.APPROVED);
                order.setApprovedAt(LocalDateTime.now());
                order.setApprovedBy("系统自动审核");
                this.updateById(order);
                doExecute(order.getId());
                return;
            }
            this.updateById(order);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(InventoryOrderApproveDTO dto) {
        withOrderActionLock(dto.getOrderId(), "approve", () -> {
            InventoryOrderDO order = requireOrder(dto.getOrderId());
            List<InventoryOrderItemDO> items = listOrderItems(order.getId());
            InventoryOrderStatus next = InventoryOrderStateMachine.onApprove(order.getOrderStatus(), Boolean.TRUE.equals(dto.getApproved()));
            order.setOrderStatus(next);
            if (next == InventoryOrderStatus.APPROVED) {
                order.setApprovedAt(LocalDateTime.now());
                order.setApprovedBy(currentApproverName());
                if (dto.getRemark() != null && !dto.getRemark().isBlank()) {
                    order.setRemark(dto.getRemark().trim());
                }
                this.updateById(order);
                doExecute(order.getId());
                return;
            }
            if (dto.getRemark() != null && !dto.getRemark().isBlank()) {
                order.setRemark(dto.getRemark().trim());
            }
            if (isOutboundType(order.getOrderType())) {
                releaseOutboundOrderItems(order, items);
            }
            this.updateById(order);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void execute(Long orderId) {
        withOrderActionLock(orderId, "execute", () -> doExecute(orderId));
    }

    private void doExecute(Long orderId) {
        InventoryOrderDO order = requireOrder(orderId);
        InventoryOrderStateMachine.assertCanExecute(order.getOrderStatus());
        List<InventoryOrderItemDO> items = inventoryOrderItemMapper.selectList(
                new LambdaQueryWrapper<InventoryOrderItemDO>().eq(InventoryOrderItemDO::getOrderId, orderId)
        );
        if (items == null || items.isEmpty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "订单明细不能为空");
        }

        for (InventoryOrderItemDO item : items) {
            InventorySkuLocationBindDTO bindDTO = new InventorySkuLocationBindDTO(
                    item.getSkuId(),
                    order.getWarehouseId(),
                    item.getLocationId(),
                    item.getBatchCode()
            );
            inventoryService.bindSkuToLocation(bindDTO);

            if (isOutboundType(order.getOrderType())) {
                inventoryService.consumeLockedStock(new InventoryStockChangeDTO(
                        item.getSkuId(),
                        order.getWarehouseId(),
                        item.getLocationId(),
                        Math.abs(item.getChangeQty()),
                        order.getOrderType().getValue(),
                        order.getOrderNo(),
                        item.getBatchCode()
                ));
            } else {
                InventoryStockChangeDTO stockDTO = new InventoryStockChangeDTO(
                        item.getSkuId(),
                        order.getWarehouseId(),
                        item.getLocationId(),
                        item.getChangeQty(),
                        order.getOrderType().getValue(),
                        order.getOrderNo(),
                        item.getBatchCode()
                );
                inventoryService.changeStock(stockDTO);

                // 入库执行后，把批次成本沉淀到批次档案，供后续出库（FIFO/FEFO）结转成本使用
                BigDecimal itemUnitCost = normalizeMoney(item.getUnitCost());
                if (itemUnitCost != null && itemUnitCost.compareTo(BigDecimal.ZERO) > 0
                        && item.getBatchCode() != null && !item.getBatchCode().isBlank()) {
                    StockBatchDO batch = stockBatchMapper.selectOne(new LambdaQueryWrapper<StockBatchDO>()
                            .eq(StockBatchDO::getSkuId, item.getSkuId())
                            .eq(StockBatchDO::getBatchNo, item.getBatchCode()));
                    if (batch != null) {
                        BigDecimal existed = normalizeMoney(batch.getUnitCost());
                        if (existed == null || existed.compareTo(BigDecimal.ZERO) <= 0) {
                            batch.setUnitCost(itemUnitCost);
                            stockBatchMapper.updateById(batch);
                        }
                    }
                }
            }
        }

        order.setOrderStatus(InventoryOrderStatus.EXECUTED);
        order.setExecutedAt(LocalDateTime.now());
        this.updateById(order);
    }

    private BigDecimal normalizeMoney(BigDecimal v) {
        if (v == null) return null;
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    private PricingQuoteDTO buildPricingQuoteDTO(
            InventoryOrderType orderType,
            Long customerId,
            com.yueshu.busi.customer.enumclass.SettlementType settlementType,
            InventoryOrderItemCreateDTO item
    ) {
        PricingQuoteDTO quoteDTO = new PricingQuoteDTO();
        quoteDTO.setSkuId(item.getSkuId());
        quoteDTO.setCustomerId(customerId);
        quoteDTO.setSettlementType(settlementType);
        quoteDTO.setOrderType(orderType);
        quoteDTO.setQty(item.getChangeQty());
        quoteDTO.setBizDate(LocalDateTime.now());
        return quoteDTO;
    }

    private void insertPriceAudit(InventoryOrderDO order, InventoryOrderItemDO item, Long customerId, BigDecimal unitPrice, BigDecimal bottomLinePrice) {
        OrderPriceAuditDO audit = OrderPriceAuditDO.builder()
                .orderId(order.getId())
                .orderItemId(item.getId())
                .skuId(item.getSkuId())
                .customerId(customerId)
                .inputUnitPrice(unitPrice)
                .bottomLinePrice(bottomLinePrice)
                .auditStatus("PENDING")
                .build();
        orderPriceAuditMapper.insert(audit);
    }

    private BigDecimal calcAmount(int absQty, BigDecimal unit) {
        if (unit == null) return BigDecimal.ZERO;
        return unit.multiply(BigDecimal.valueOf(absQty)).setScale(2, RoundingMode.HALF_UP);
    }

    private Map<String, BigDecimal> resolveBatchUnitCostMap(Long skuId, List<InventoryBatchRecommendVO> batches) {
        if (skuId == null || batches == null || batches.isEmpty()) return Map.of();
        Set<String> batchNos = batches.stream()
                .map(InventoryBatchRecommendVO::getBatchCode)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .collect(Collectors.toSet());
        if (batchNos.isEmpty()) return Map.of();
        List<StockBatchDO> rows = stockBatchMapper.selectList(new LambdaQueryWrapper<StockBatchDO>()
                .eq(StockBatchDO::getSkuId, skuId)
                .in(StockBatchDO::getBatchNo, batchNos));
        if (rows == null || rows.isEmpty()) return Map.of();
        return rows.stream()
                .filter(r -> r.getBatchNo() != null && !r.getBatchNo().isBlank())
                .collect(Collectors.toMap(
                        StockBatchDO::getBatchNo,
                        r -> normalizeMoney(r.getUnitCost()) == null ? BigDecimal.ZERO : normalizeMoney(r.getUnitCost()),
                        (a, b) -> a
                ));
    }

    private BigDecimal resolveOutboundUnitCost(Long skuId, String batchCode, BigDecimal providedUnitCost, Sku sku) {
        return resolveOutboundUnitCost(skuId, batchCode, providedUnitCost, sku, Map.of());
    }

    private BigDecimal resolveOutboundUnitCost(
            Long skuId,
            String batchCode,
            BigDecimal providedUnitCost,
            Sku sku,
            Map<String, BigDecimal> batchUnitCostMap
    ) {
        BigDecimal u = normalizeMoney(providedUnitCost);
        if (u != null && u.compareTo(BigDecimal.ZERO) > 0) return u;
        String bn = batchCode == null ? null : batchCode.trim();
        if (bn != null && !bn.isBlank()) {
            BigDecimal fromMap = batchUnitCostMap.get(bn);
            if (fromMap != null && fromMap.compareTo(BigDecimal.ZERO) > 0) return fromMap;
            // 兜底：单批次查询（避免 map 未包含）
            StockBatchDO batch = stockBatchMapper.selectOne(new LambdaQueryWrapper<StockBatchDO>()
                    .eq(StockBatchDO::getSkuId, skuId)
                    .eq(StockBatchDO::getBatchNo, bn));
            if (batch != null) {
                BigDecimal bCost = normalizeMoney(batch.getUnitCost());
                if (bCost != null && bCost.compareTo(BigDecimal.ZERO) > 0) return bCost;
            }
        }
        BigDecimal skuCost = normalizeMoney(sku == null ? null : sku.getCostPrice());
        return skuCost == null ? BigDecimal.ZERO : skuCost;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId, String remark) {
        withOrderActionLock(orderId, "cancel", () -> {
            InventoryOrderDO order = requireOrder(orderId);
            if (order.getOrderStatus() != InventoryOrderStatus.DRAFT
                    && order.getOrderStatus() != InventoryOrderStatus.PENDING_APPROVAL) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "当前状态不允许作废");
            }
            order.setOrderStatus(InventoryOrderStatus.CANCELLED);
            if (remark != null && !remark.isBlank()) {
                order.setRemark(remark.trim());
            }
            if (isOutboundType(order.getOrderType())) {
                releaseOutboundOrderItems(order, listOrderItems(order.getId()));
            }
            this.updateById(order);
        });
    }

    private void withOrderActionLock(Long orderId, String action, Runnable actionRunner) {
        String lockKey = "wms:inventory-order:action-lock:" + orderId + ":" + action;
        RLock lock = redissonClient.getLock(lockKey);
        boolean locked = false;
        try {
            locked = lock.tryLock(2, 20, TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "单据处理中，请勿重复提交");
            }
            actionRunner.run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "获取单据锁被中断");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private List<InventoryOrderItemDO> listOrderItems(Long orderId) {
        return inventoryOrderItemMapper.selectList(
                new LambdaQueryWrapper<InventoryOrderItemDO>().eq(InventoryOrderItemDO::getOrderId, orderId)
        );
    }

    private void lockOutboundOrderItems(InventoryOrderDO order, List<InventoryOrderItemDO> items) {
        for (InventoryOrderItemDO item : items) {
            inventoryService.lockStock(new InventoryStockChangeDTO(
                    item.getSkuId(),
                    order.getWarehouseId(),
                    item.getLocationId(),
                    Math.abs(item.getChangeQty()),
                    order.getOrderType().getValue(),
                    order.getOrderNo(),
                    item.getBatchCode()
            ));
        }
    }

    private void releaseOutboundOrderItems(InventoryOrderDO order, List<InventoryOrderItemDO> items) {
        for (InventoryOrderItemDO item : items) {
            inventoryService.releaseLockedStock(new InventoryStockChangeDTO(
                    item.getSkuId(),
                    order.getWarehouseId(),
                    item.getLocationId(),
                    Math.abs(item.getChangeQty()),
                    order.getOrderType().getValue(),
                    order.getOrderNo(),
                    item.getBatchCode()
            ));
        }
    }

    private InventoryOrderDO requireOrder(Long orderId) {
        InventoryOrderDO order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "库存单据不存在");
        }
        return order;
    }

    private String generateOrderNo(InventoryOrderType type) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String likePrefix = getBizPrefix(type) + date;
        int seq = nextOrderNoSeq(likePrefix);
        return likePrefix + String.format("%06d", seq);
    }

    private String normalizeBizNo(String rawBizNo) {
        if (rawBizNo == null) return null;
        String trimmed = rawBizNo.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * 业务单号优先使用外部来源号；若未提供，则系统生成独立业务单号。
     * 注意：业务单号与WMS单据号必须解耦，不能相同。
     */
    private String resolveBizNo(String rawBizNo) {
        String normalized = normalizeBizNo(rawBizNo);
        if (normalized != null) {
            return normalized;
        }
        return generateBizNo();
    }

    private String currentApproverName() {
        String name = UserContext.getCurrentUser().getUserNameAndRealName();
        if (name == null || name.isBlank()) {
            return "TENANT_ADMIN";
        }
        return name;
    }

    private String generateBizNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String likePrefix = "BIZ" + date;
        int seq = nextBizNoSeq(likePrefix);
        return likePrefix + String.format("%06d", seq);
    }

    private int nextBizNoSeq(String likePrefix) {
        InventoryOrderDO last = this.getOne(
                new LambdaQueryWrapper<InventoryOrderDO>().likeRight(InventoryOrderDO::getBizNo, likePrefix)
                        .orderByDesc(InventoryOrderDO::getBizNo)
                        .last("limit 1"),
                false
        );
        if (last == null || last.getBizNo() == null) return 1;
        return nextSixDigitSeq(last.getBizNo(), likePrefix);
    }

    private boolean isOutboundType(InventoryOrderType type) {
        return type == InventoryOrderType.SALE_OUT
                || type == InventoryOrderType.EXCHANGE_OUT
                || type == InventoryOrderType.OTHER_OUT
                || type == InventoryOrderType.STOCK_LOSS;
    }

    private String getBizPrefix(InventoryOrderType type) {
        if (isOutboundType(type)) return "CK";
        if (type == InventoryOrderType.STOCK_TAKE) return "PD";
        return "RK";
    }

    private int nextOrderNoSeq(String likePrefix) {
        InventoryOrderDO last = this.getOne(
                new LambdaQueryWrapper<InventoryOrderDO>().likeRight(InventoryOrderDO::getOrderNo, likePrefix)
                        .orderByDesc(InventoryOrderDO::getOrderNo)
                        .last("limit 1"),
                false
        );
        if (last == null || last.getOrderNo() == null) return 1;
        return nextSixDigitSeq(last.getOrderNo(), likePrefix);
    }

    /**
     * 批次号规则：
     * 1) 入库单（采购/退货）允许人工录入；若未录入则系统自动生成（PC/RT + 日期 + 6位流水）
     * 2) 其他类型沿用传入值（可为空）
     */
    private String resolveBatchCode(
            InventoryOrderType orderType,
            Long warehouseId,
            Long skuId,
            Long locationId,
            Integer changeQty,
            String rawBatchCode
    ) {
        if (isOutboundType(orderType)) {
            if (rawBatchCode != null && !rawBatchCode.trim().isBlank()) {
                return rawBatchCode.trim();
            }
            return inventoryService.recommendOutboundBatch(buildRecommendDTO(
                    skuId, warehouseId, locationId, changeQty, "FIFO"
            )).getBatchCode();
        }

        if (rawBatchCode != null && !rawBatchCode.trim().isBlank()) {
            return rawBatchCode.trim();
        }
        if (orderType != InventoryOrderType.PURCHASE_IN
                && orderType != InventoryOrderType.RETURN_IN
                && orderType != InventoryOrderType.EXCHANGE_IN) {
            return null;
        }
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String likePrefix;
        if (orderType == InventoryOrderType.PURCHASE_IN) {
            likePrefix = "PC" + date;
        } else if (orderType == InventoryOrderType.RETURN_IN) {
            likePrefix = "RT" + date;
        } else {
            likePrefix = "EI" + date; // Exchange In
        }
        InventoryOrderItemDO last = inventoryOrderItemMapper.selectOne(
                new LambdaQueryWrapper<InventoryOrderItemDO>()
                        .likeRight(InventoryOrderItemDO::getBatchCode, likePrefix)
                        .orderByDesc(InventoryOrderItemDO::getBatchCode)
                        .last("limit 1")
        );
        int seq = 1;
        if (last != null && last.getBatchCode() != null) {
            seq = nextSixDigitSeq(last.getBatchCode(), likePrefix);
        }
        return likePrefix + String.format("%06d", seq);
    }

    private InventoryBatchRecommendDTO buildRecommendDTO(
            Long skuId,
            Long warehouseId,
            Long locationId,
            Integer changeQty,
            String strategy
    ) {
        InventoryBatchRecommendDTO dto = new InventoryBatchRecommendDTO();
        dto.setSkuId(skuId);
        dto.setWarehouseId(warehouseId);
        dto.setLocationId(locationId);
        dto.setRequiredQty(Math.max(1, Math.abs(changeQty == null ? 0 : changeQty)));
        dto.setStrategy(strategy);
        return dto;
    }

    private int nextSixDigitSeq(String currentCode, String prefix) {
        String code = currentCode == null ? "" : currentCode.trim();
        if (!code.startsWith(prefix) || code.length() < prefix.length() + 6) return 1;
        String suffix = code.substring(code.length() - 6);
        try {
            return Integer.parseInt(suffix) + 1;
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }

    private void validateOrderDirection(InventoryOrderType type, List<InventoryOrderItemCreateDTO> items) {
        boolean requirePositive = type == InventoryOrderType.PURCHASE_IN
                || type == InventoryOrderType.RETURN_IN
                || type == InventoryOrderType.EXCHANGE_IN;
        boolean requireNegative = type == InventoryOrderType.SALE_OUT
                || type == InventoryOrderType.EXCHANGE_OUT
                || type == InventoryOrderType.OTHER_OUT
                || type == InventoryOrderType.STOCK_LOSS;
        if (!requirePositive && !requireNegative) return;

        for (InventoryOrderItemCreateDTO item : items) {
            if (item.getChangeQty() == null || item.getChangeQty() == 0) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "库存变化量不能为0");
            }
            if (requirePositive && item.getChangeQty() < 0) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "入库单明细库存变化量必须为正数");
            }
            if (requireNegative && item.getChangeQty() > 0) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "出库单明细库存变化量必须为负数");
            }
        }
    }
}

