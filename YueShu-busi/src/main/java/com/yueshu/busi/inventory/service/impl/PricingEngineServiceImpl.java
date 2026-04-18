package com.yueshu.busi.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.busi.customer.domain.entity.CustomerDO;
import com.yueshu.busi.customer.enumclass.CustomerLevel;
import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.customer.mapper.CustomerMapper;
import com.yueshu.busi.inventory.domain.dto.PricingQuoteDTO;
import com.yueshu.busi.inventory.domain.entity.InventoryOrderDO;
import com.yueshu.busi.inventory.domain.entity.InventoryOrderItemDO;
import com.yueshu.busi.inventory.domain.entity.PriceAdjustRuleDO;
import com.yueshu.busi.inventory.domain.entity.PriceRuleDO;
import com.yueshu.busi.inventory.domain.entity.PriceRuleItemDO;
import com.yueshu.busi.inventory.domain.entity.Sku;
import com.yueshu.busi.inventory.domain.vo.PricingQuoteVO;
import com.yueshu.busi.inventory.enumclass.InventoryOrderStatus;
import com.yueshu.busi.inventory.enumclass.InventoryOrderType;
import com.yueshu.busi.inventory.enumclass.PriceAdjustType;
import com.yueshu.busi.inventory.enumclass.PriceCalcType;
import com.yueshu.busi.inventory.enumclass.PriceRuleType;
import com.yueshu.busi.inventory.enumclass.PriceSource;
import com.yueshu.busi.inventory.mapper.InventoryOrderItemMapper;
import com.yueshu.busi.inventory.mapper.InventoryOrderMapper;
import com.yueshu.busi.inventory.mapper.PriceAdjustRuleMapper;
import com.yueshu.busi.inventory.mapper.PriceRuleItemMapper;
import com.yueshu.busi.inventory.mapper.PriceRuleMapper;
import com.yueshu.busi.inventory.mapper.SkuMapper;
import com.yueshu.busi.inventory.service.PricingEngineService;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class PricingEngineServiceImpl implements PricingEngineService {
    @Autowired
    private PriceRuleMapper priceRuleMapper;
    @Autowired
    private PriceRuleItemMapper priceRuleItemMapper;
    @Autowired
    private PriceAdjustRuleMapper priceAdjustRuleMapper;
    @Autowired
    private CustomerMapper customerMapper;
    @Autowired
    private SkuMapper skuMapper;
    @Autowired
    private InventoryOrderMapper inventoryOrderMapper;
    @Autowired
    private InventoryOrderItemMapper inventoryOrderItemMapper;

    @Override
    public PricingQuoteVO quote(PricingQuoteDTO dto) {
        Sku sku = skuMapper.selectById(dto.getSkuId());
        if (sku == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "SKU不存在");
        }
        LocalDateTime now = dto.getBizDate() == null ? LocalDateTime.now() : dto.getBizDate();
        CustomerDO customer = dto.getCustomerId() == null ? null : customerMapper.selectById(dto.getCustomerId());
        CustomerLevel level = customer == null ? null : customer.getCustomerLevel();
        SettlementType settlementType = dto.getSettlementType() != null ? dto.getSettlementType() : (customer == null ? null : customer.getSettlementType());

        BigDecimal basePrice = isOutboundOrderType(dto.getOrderType())
                ? nvlMoney(sku.getSalePrice())
                : nvlMoney(sku.getCostPrice());
        BigDecimal unitCost = nvlMoney(sku.getCostPrice());

        MatchResult matchResult = matchRulePrice(dto.getSkuId(), dto.getCustomerId(), level, settlementType, basePrice, now);
        BigDecimal unitPrice = matchResult.price == null ? basePrice : matchResult.price;
        String source = matchResult.source == null ? PriceSource.STANDARD.getValue() : matchResult.source;
        Long matchedRuleId = matchResult.ruleId;

        if (PriceSource.STANDARD.getValue().equals(source) && settlementType != null) {
            PriceAdjustRuleDO adjustRule = pickActiveAdjustRule(settlementType, now);
            if (adjustRule != null) {
                unitPrice = applyAdjustRule(basePrice, adjustRule);
                source = PriceSource.SETTLEMENT_ADJUST.getValue();
            }
        }

        int qty = dto.getQty() == null ? 1 : Math.max(1, Math.abs(dto.getQty()));
        BigDecimal amount = unitPrice.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);

        PriceHistory history = loadPriceHistory(dto.getCustomerId(), dto.getSkuId());
        return PricingQuoteVO.builder()
                .unitPrice(unitPrice)
                .unitCost(unitCost)
                .amount(amount)
                .priceSource(source)
                .matchedRuleId(matchedRuleId)
                .bottomLinePrice(unitCost)
                .bottomLineViolated(unitPrice.compareTo(unitCost) < 0)
                .lastDealPrice(history.lastDealPrice)
                .historyLowestPrice(history.historyLowestPrice)
                .build();
    }

    private MatchResult matchRulePrice(Long skuId, Long customerId, CustomerLevel level, SettlementType settlementType, BigDecimal basePrice, LocalDateTime now) {
        List<PriceRuleDO> rules = priceRuleMapper.selectList(new LambdaQueryWrapper<PriceRuleDO>()
                .eq(PriceRuleDO::getEnabled, true)
                .and(w -> w.isNull(PriceRuleDO::getEffectiveFrom).or().le(PriceRuleDO::getEffectiveFrom, now))
                .and(w -> w.isNull(PriceRuleDO::getEffectiveTo).or().ge(PriceRuleDO::getEffectiveTo, now))
                .orderByAsc(PriceRuleDO::getPriority)
                .orderByDesc(PriceRuleDO::getId));
        if (rules == null || rules.isEmpty()) {
            return MatchResult.empty();
        }
        for (PriceRuleDO rule : rules) {
            PriceRuleItemDO item = pickRuleItem(rule.getId(), skuId, customerId, level, settlementType, now);
            if (item == null) continue;
            BigDecimal p = computeByCalcType(item.getCalcType(), item.getPriceValue(), basePrice);
            return new MatchResult(p, mapSource(rule.getRuleType()), rule.getId());
        }
        return MatchResult.empty();
    }

    private PriceRuleItemDO pickRuleItem(Long ruleId, Long skuId, Long customerId, CustomerLevel level, SettlementType settlementType, LocalDateTime now) {
        List<PriceRuleItemDO> items = priceRuleItemMapper.selectList(new LambdaQueryWrapper<PriceRuleItemDO>()
                .eq(PriceRuleItemDO::getRuleId, ruleId)
                .eq(PriceRuleItemDO::getSkuId, skuId)
                .eq(PriceRuleItemDO::getEnabled, true)
                .and(w -> w.isNull(PriceRuleItemDO::getEffectiveFrom).or().le(PriceRuleItemDO::getEffectiveFrom, now))
                .and(w -> w.isNull(PriceRuleItemDO::getEffectiveTo).or().ge(PriceRuleItemDO::getEffectiveTo, now))
                .orderByDesc(PriceRuleItemDO::getId));
        if (items == null || items.isEmpty()) return null;
        for (PriceRuleItemDO item : items) {
            if (item.getCustomerId() != null && !item.getCustomerId().equals(customerId)) continue;
            if (item.getCustomerLevel() != null && item.getCustomerLevel() != level) continue;
            if (item.getSettlementType() != null && item.getSettlementType() != settlementType) continue;
            return item;
        }
        return null;
    }

    private PriceAdjustRuleDO pickActiveAdjustRule(SettlementType settlementType, LocalDateTime now) {
        List<PriceAdjustRuleDO> rules = priceAdjustRuleMapper.selectList(new LambdaQueryWrapper<PriceAdjustRuleDO>()
                .eq(PriceAdjustRuleDO::getSettlementType, settlementType)
                .eq(PriceAdjustRuleDO::getEnabled, true)
                .and(w -> w.isNull(PriceAdjustRuleDO::getEffectiveFrom).or().le(PriceAdjustRuleDO::getEffectiveFrom, now))
                .and(w -> w.isNull(PriceAdjustRuleDO::getEffectiveTo).or().ge(PriceAdjustRuleDO::getEffectiveTo, now))
                .orderByDesc(PriceAdjustRuleDO::getId));
        return (rules == null || rules.isEmpty()) ? null : rules.get(0);
    }

    private BigDecimal applyAdjustRule(BigDecimal basePrice, PriceAdjustRuleDO rule) {
        BigDecimal value = nvlMoney(rule.getAdjustValue());
        if (rule.getAdjustType() == PriceAdjustType.AMOUNT) {
            return basePrice.add(value).setScale(2, RoundingMode.HALF_UP);
        }
        return basePrice.multiply(BigDecimal.ONE.add(value)).setScale(2, RoundingMode.HALF_UP);
    }

    private PriceHistory loadPriceHistory(Long customerId, Long skuId) {
        if (customerId == null || skuId == null) {
            return new PriceHistory(null, null);
        }
        List<InventoryOrderDO> orders = inventoryOrderMapper.selectList(new LambdaQueryWrapper<InventoryOrderDO>()
                .eq(InventoryOrderDO::getCustomerId, customerId)
                .eq(InventoryOrderDO::getOrderStatus, InventoryOrderStatus.EXECUTED)
                .in(InventoryOrderDO::getOrderType, Set.of(InventoryOrderType.SALE_OUT, InventoryOrderType.EXCHANGE_OUT))
                .orderByDesc(InventoryOrderDO::getExecutedAt)
                .last("limit 200"));
        if (orders == null || orders.isEmpty()) return new PriceHistory(null, null);
        List<Long> orderIds = orders.stream().map(InventoryOrderDO::getId).toList();
        List<InventoryOrderItemDO> items = inventoryOrderItemMapper.selectList(new LambdaQueryWrapper<InventoryOrderItemDO>()
                .in(InventoryOrderItemDO::getOrderId, orderIds)
                .eq(InventoryOrderItemDO::getSkuId, skuId)
                .orderByDesc(InventoryOrderItemDO::getCreateTime));
        if (items == null || items.isEmpty()) return new PriceHistory(null, null);
        BigDecimal last = null;
        BigDecimal lowest = null;
        for (InventoryOrderItemDO item : items) {
            BigDecimal p = item.getUnitPrice();
            if (p == null) continue;
            if (last == null) last = p;
            if (lowest == null || p.compareTo(lowest) < 0) lowest = p;
        }
        return new PriceHistory(last, lowest);
    }

    private String mapSource(PriceRuleType ruleType) {
        if (ruleType == PriceRuleType.CUSTOMER_SPECIAL) return PriceSource.CUSTOMER_SPECIAL.getValue();
        if (ruleType == PriceRuleType.CUSTOMER_LEVEL) return PriceSource.CUSTOMER_LEVEL.getValue();
        if (ruleType == PriceRuleType.SETTLEMENT_TABLE) return PriceSource.SETTLEMENT_TABLE.getValue();
        return PriceSource.STANDARD.getValue();
    }

    private BigDecimal computeByCalcType(PriceCalcType calcType, BigDecimal priceValue, BigDecimal basePrice) {
        BigDecimal v = nvlMoney(priceValue);
        if (calcType == PriceCalcType.RATE) {
            return basePrice.multiply(v).setScale(2, RoundingMode.HALF_UP);
        }
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal nvlMoney(BigDecimal value) {
        if (value == null) return BigDecimal.ZERO;
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isOutboundOrderType(InventoryOrderType orderType) {
        return orderType == InventoryOrderType.SALE_OUT
                || orderType == InventoryOrderType.OTHER_OUT
                || orderType == InventoryOrderType.EXCHANGE_OUT
                || orderType == InventoryOrderType.STOCK_LOSS;
    }

    private record MatchResult(BigDecimal price, String source, Long ruleId) {
        static MatchResult empty() {
            return new MatchResult(null, null, null);
        }
    }

    private record PriceHistory(BigDecimal lastDealPrice, BigDecimal historyLowestPrice) {
    }
}

