package com.yueshu.busi.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.busi.inventory.domain.dto.InventoryBatchRecommendDTO;
import com.yueshu.busi.inventory.domain.dto.InventorySkuLocationBindDTO;
import com.yueshu.busi.inventory.domain.dto.InventoryStockChangeDTO;
import com.yueshu.busi.inventory.domain.entity.InventoryDO;
import com.yueshu.busi.inventory.domain.entity.LocationDO;
import com.yueshu.busi.inventory.domain.entity.Sku;
import com.yueshu.busi.inventory.mapper.InventoryMapper;
import com.yueshu.busi.inventory.mapper.LocationMapper;
import com.yueshu.busi.inventory.mapper.StockBatchMapper;
import com.yueshu.busi.inventory.domain.entity.StockBatchDO;
import com.yueshu.busi.inventory.domain.vo.InventoryBatchRecommendVO;
import com.yueshu.busi.inventory.service.InventoryService;
import com.yueshu.busi.inventory.service.SkuService;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class InventoryServiceImpl extends BaseServiceImpl<InventoryMapper, InventoryDO> implements InventoryService {
    @Autowired
    private SkuService skuService;
    @Autowired
    private LocationMapper locationMapper;
    @Autowired
    private StockBatchMapper stockBatchMapper;
    @Autowired
    private RedissonClient redissonClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindSkuToLocation(InventorySkuLocationBindDTO dto) {
        Sku sku = skuService.getById(dto.getSkuId());
        if (sku == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "SKU不存在");
        }
        LocationDO location = locationMapper.selectById(dto.getLocationId());
        if (location == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "库位不存在");
        }
        if (!dto.getWarehouseId().equals(location.getWarehouseId())) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "库位不属于当前仓库");
        }

        String batchCode = normalizeBatchCode(dto.getBatchCode());
        InventoryDO existed = findInventory(dto.getSkuId(), dto.getWarehouseId(), dto.getLocationId(), batchCode);
        if (existed != null) return;

        InventoryDO row = InventoryDO.builder()
                .skuId(dto.getSkuId())
                .warehouseId(dto.getWarehouseId())
                .locationId(dto.getLocationId())
                .quantity(0)
                .lockedQuantity(0)
                .batchCode(batchCode)
                .build();
        this.save(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStock(InventoryStockChangeDTO dto) {
        if (dto.getChangeQty() == null || dto.getChangeQty() == 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "库存变更数量不能为0");
        }
        LocationDO location = locationMapper.selectById(dto.getLocationId());
        if (location == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "库位不存在");
        }
        if (!dto.getWarehouseId().equals(location.getWarehouseId())) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "库位不属于当前仓库");
        }

        withInventoryBizSkuLock(dto.getBizNo(), dto.getSkuId(), () -> {
            String batchCode = normalizeBatchCode(dto.getBatchCode());
            InventoryDO row = findInventory(dto.getSkuId(), dto.getWarehouseId(), dto.getLocationId(), batchCode);
            if (row == null) {
                if (dto.getChangeQty() < 0) {
                    throw new BusinessException(ResultCode.VALIDATE_FAILED, "该库位无可用库存，无法出库");
                }
                row = InventoryDO.builder()
                        .skuId(dto.getSkuId())
                        .warehouseId(dto.getWarehouseId())
                        .locationId(dto.getLocationId())
                        .quantity(0)
                        .lockedQuantity(0)
                        .batchCode(batchCode)
                        .build();
                this.save(row);
            }

            int currentQty = row.getQuantity() == null ? 0 : row.getQuantity();
            int afterQty = currentQty + dto.getChangeQty();
            if (afterQty < 0) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "库位库存不足");
            }
            row.setQuantity(afterQty);
            this.updateById(row);

            skuService.changeStock(
                    dto.getSkuId(),
                    dto.getChangeQty(),
                    dto.getBizType(),
                    dto.getBizNo(),
                    batchCode
            );
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void lockStock(InventoryStockChangeDTO dto) {
        if (dto.getChangeQty() == null || dto.getChangeQty() <= 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "锁定库存数量必须大于0");
        }
        withInventoryBizSkuLock(dto.getBizNo(), dto.getSkuId(), () -> {
            String batchCode = normalizeBatchCode(dto.getBatchCode());
            InventoryDO row = findInventory(dto.getSkuId(), dto.getWarehouseId(), dto.getLocationId(), batchCode);
            if (row == null) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "该库位无库存记录，无法锁定");
            }
            int qty = row.getQuantity() == null ? 0 : row.getQuantity();
            int locked = row.getLockedQuantity() == null ? 0 : row.getLockedQuantity();
            int available = qty - locked;
            if (available < dto.getChangeQty()) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "可用库存不足，无法锁定");
            }
            row.setLockedQuantity(locked + dto.getChangeQty());
            this.updateById(row);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void releaseLockedStock(InventoryStockChangeDTO dto) {
        if (dto.getChangeQty() == null || dto.getChangeQty() <= 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "释放锁定库存数量必须大于0");
        }
        withInventoryBizSkuLock(dto.getBizNo(), dto.getSkuId(), () -> {
            String batchCode = normalizeBatchCode(dto.getBatchCode());
            InventoryDO row = findInventory(dto.getSkuId(), dto.getWarehouseId(), dto.getLocationId(), batchCode);
            if (row == null) {
                return;
            }
            int locked = row.getLockedQuantity() == null ? 0 : row.getLockedQuantity();
            if (locked <= 0) {
                return;
            }
            int afterLocked = locked - dto.getChangeQty();
            if (afterLocked < 0) {
                row.setLockedQuantity(0);
                this.updateById(row);
                return;
            }
            row.setLockedQuantity(afterLocked);
            this.updateById(row);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void consumeLockedStock(InventoryStockChangeDTO dto) {
        if (dto.getChangeQty() == null || dto.getChangeQty() <= 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "扣减锁定库存数量必须大于0");
        }
        withInventoryBizSkuLock(dto.getBizNo(), dto.getSkuId(), () -> {
            String batchCode = normalizeBatchCode(dto.getBatchCode());
            InventoryDO row = findInventory(dto.getSkuId(), dto.getWarehouseId(), dto.getLocationId(), batchCode);
            if (row == null) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "库存记录不存在，无法执行出库");
            }
            int qty = row.getQuantity() == null ? 0 : row.getQuantity();
            int locked = row.getLockedQuantity() == null ? 0 : row.getLockedQuantity();
            if (locked < dto.getChangeQty()) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "锁定库存不足，无法执行出库");
            }
            if (qty < dto.getChangeQty()) {
                throw new BusinessException(ResultCode.VALIDATE_FAILED, "库存不足，无法执行出库");
            }
            row.setLockedQuantity(locked - dto.getChangeQty());
            row.setQuantity(qty - dto.getChangeQty());
            this.updateById(row);

            skuService.changeStock(
                    dto.getSkuId(),
                    -dto.getChangeQty(),
                    dto.getBizType(),
                    dto.getBizNo(),
                    batchCode
            );
        });
    }

    @Override
    public InventoryBatchRecommendVO recommendOutboundBatch(InventoryBatchRecommendDTO dto) {
        if (dto.getRequiredQty() == null || dto.getRequiredQty() <= 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "出库数量必须大于0");
        }
        String strategy = normalizeStrategy(dto.getStrategy());
        List<InventoryDO> candidates = this.list(new LambdaQueryWrapper<InventoryDO>()
                .eq(InventoryDO::getSkuId, dto.getSkuId())
                .eq(InventoryDO::getWarehouseId, dto.getWarehouseId())
                .eq(InventoryDO::getLocationId, dto.getLocationId())
                .gt(InventoryDO::getQuantity, 0)
                .isNotNull(InventoryDO::getBatchCode));
        candidates = candidates.stream()
                .filter(it -> (it.getQuantity() == null ? 0 : it.getQuantity())
                        - (it.getLockedQuantity() == null ? 0 : it.getLockedQuantity()) > 0)
                .toList();
        if (candidates == null || candidates.isEmpty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "当前库位无可用批次库存");
        }

        Map<String, LocalDate> expiryMap = Map.of();
        InventoryDO best;
        if ("FEFO".equals(strategy)) {
            Set<String> batchCodes = candidates.stream()
                    .map(InventoryDO::getBatchCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Map<String, LocalDate> map = batchCodes.isEmpty() ? Map.of() :
                    stockBatchMapper.selectList(new LambdaQueryWrapper<StockBatchDO>()
                                    .eq(StockBatchDO::getSkuId, dto.getSkuId())
                                    .in(StockBatchDO::getBatchNo, batchCodes))
                            .stream()
                            .collect(Collectors.toMap(
                                    StockBatchDO::getBatchNo,
                                    StockBatchDO::getExpiryDate,
                                    (a, b) -> a
                            ));
            final Map<String, LocalDate> expiryMapFinal = map;
            best = candidates.stream()
                    .sorted(Comparator
                            .comparing((InventoryDO it) -> expiryMapFinal.get(it.getBatchCode()), Comparator.nullsLast(LocalDate::compareTo))
                            .thenComparing(InventoryDO::getCreateTime, Comparator.nullsLast((a, b) -> a.compareTo(b)))
                            .thenComparing(InventoryDO::getId, Comparator.nullsLast(Long::compareTo)))
                    .findFirst()
                    .orElse(null);
            expiryMap = map;
        } else {
            best = candidates.stream()
                    .sorted(Comparator
                            .comparing(InventoryDO::getCreateTime, Comparator.nullsLast((a, b) -> a.compareTo(b)))
                            .thenComparing(InventoryDO::getId, Comparator.nullsLast(Long::compareTo)))
                    .findFirst()
                    .orElse(null);
        }
        if (best == null || best.getBatchCode() == null || best.getBatchCode().isBlank()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "未找到可推荐的批次");
        }
        int bestAvailable = (best.getQuantity() == null ? 0 : best.getQuantity())
                - (best.getLockedQuantity() == null ? 0 : best.getLockedQuantity());
        if (bestAvailable < dto.getRequiredQty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "推荐批次数量不足，请拆分出库或调整策略");
        }
        return new InventoryBatchRecommendVO(
                best.getBatchCode(),
                bestAvailable,
                strategy,
                expiryMap.get(best.getBatchCode()),
                best.getCreateTime()
        );
    }

    @Override
    public List<InventoryBatchRecommendVO> recommendOutboundBatches(InventoryBatchRecommendDTO dto) {
        if (dto.getRequiredQty() == null || dto.getRequiredQty() <= 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "出库数量必须大于0");
        }
        String strategy = normalizeStrategy(dto.getStrategy());

        List<InventoryDO> candidates = this.list(new LambdaQueryWrapper<InventoryDO>()
                .eq(InventoryDO::getSkuId, dto.getSkuId())
                .eq(InventoryDO::getWarehouseId, dto.getWarehouseId())
                .eq(InventoryDO::getLocationId, dto.getLocationId())
                .gt(InventoryDO::getQuantity, 0)
                .isNotNull(InventoryDO::getBatchCode));

        candidates = candidates.stream()
                .filter(it -> (it.getQuantity() == null ? 0 : it.getQuantity())
                        - (it.getLockedQuantity() == null ? 0 : it.getLockedQuantity()) > 0)
                .toList();

        if (candidates == null || candidates.isEmpty()) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "当前库位无可用批次库存");
        }

        Map<String, LocalDate> expiryMap = Map.of();
        List<InventoryDO> sorted;
        if ("FEFO".equals(strategy)) {
            Set<String> batchCodes = candidates.stream()
                    .map(InventoryDO::getBatchCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Map<String, LocalDate> map = batchCodes.isEmpty() ? Map.of() :
                    stockBatchMapper.selectList(new LambdaQueryWrapper<StockBatchDO>()
                                    .eq(StockBatchDO::getSkuId, dto.getSkuId())
                                    .in(StockBatchDO::getBatchNo, batchCodes))
                            .stream()
                            .collect(Collectors.toMap(
                                    StockBatchDO::getBatchNo,
                                    StockBatchDO::getExpiryDate,
                                    (a, b) -> a
                            ));
            final Map<String, LocalDate> expiryMapFinal = map;
            sorted = candidates.stream()
                    .sorted(Comparator
                            .comparing((InventoryDO it) -> expiryMapFinal.get(it.getBatchCode()), Comparator.nullsLast(LocalDate::compareTo))
                            .thenComparing(InventoryDO::getCreateTime, Comparator.nullsLast((a, b) -> a.compareTo(b)))
                            .thenComparing(InventoryDO::getId, Comparator.nullsLast(Long::compareTo)))
                    .toList();
            expiryMap = map;
        } else {
            sorted = candidates.stream()
                    .sorted(Comparator
                            .comparing(InventoryDO::getCreateTime, Comparator.nullsLast((a, b) -> a.compareTo(b)))
                            .thenComparing(InventoryDO::getId, Comparator.nullsLast(Long::compareTo)))
                    .toList();
        }

        int remaining = dto.getRequiredQty();
        List<InventoryBatchRecommendVO> result = new ArrayList<>();
        for (InventoryDO candidate : sorted) {
            int available = (candidate.getQuantity() == null ? 0 : candidate.getQuantity())
                    - (candidate.getLockedQuantity() == null ? 0 : candidate.getLockedQuantity());
            if (available <= 0) continue;
            result.add(new InventoryBatchRecommendVO(
                    candidate.getBatchCode(),
                    available,
                    strategy,
                    expiryMap.get(candidate.getBatchCode()),
                    candidate.getCreateTime()
            ));
            remaining -= available;
            if (remaining <= 0) break;
        }

        if (result.isEmpty() || remaining > 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "推荐批次数量不足，请拆分出库或调整策略");
        }
        return result;
    }

    @Override
    public Integer getAvailableOutboundBatchQty(Long skuId, Long warehouseId, Long locationId, String batchCode) {
        if (skuId == null || warehouseId == null || locationId == null || batchCode == null) {
            return 0;
        }
        String normalized = normalizeBatchCode(batchCode);
        if (normalized == null) return 0;

        InventoryDO existed = findInventory(skuId, warehouseId, locationId, normalized);
        if (existed == null) return 0;
        int qty = existed.getQuantity() == null ? 0 : existed.getQuantity();
        int locked = existed.getLockedQuantity() == null ? 0 : existed.getLockedQuantity();
        return Math.max(0, qty - locked);
    }

    private InventoryDO findInventory(Long skuId, Long warehouseId, Long locationId, String batchCode) {
        LambdaQueryWrapper<InventoryDO> query = new LambdaQueryWrapper<InventoryDO>()
                .eq(InventoryDO::getSkuId, skuId)
                .eq(InventoryDO::getWarehouseId, warehouseId)
                .eq(InventoryDO::getLocationId, locationId);
        if (batchCode == null) {
            query.isNull(InventoryDO::getBatchCode);
        } else {
            query.eq(InventoryDO::getBatchCode, batchCode);
        }
        return this.getOne(query, false);
    }

    private String normalizeBatchCode(String batchCode) {
        if (batchCode == null) return null;
        String trimmed = batchCode.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeStrategy(String strategy) {
        if (strategy == null || strategy.trim().isEmpty()) return "FIFO";
        String s = strategy.trim().toUpperCase();
        if (!"FIFO".equals(s) && !"FEFO".equals(s)) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "不支持的批次策略，仅支持 FIFO/FEFO");
        }
        return s;
    }

    private void withInventoryBizSkuLock(String bizNo, Long skuId, Runnable action) {
        String lockKey = buildInventoryLockKey(bizNo, skuId);
        RLock lock = redissonClient.getLock(lockKey);
        boolean locked = false;
        try {
            locked = lock.tryLock(3, 15, TimeUnit.SECONDS);
            if (!locked) {
                throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "库存处理中，请稍后重试");
            }
            action.run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "获取库存锁被中断");
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private String buildInventoryLockKey(String bizNo, Long skuId) {
        String safeBizNo = (bizNo == null || bizNo.isBlank()) ? "NO_BIZ" : bizNo.trim();
        Sku sku = skuService.getById(skuId);
        String skuCode = (sku == null || sku.getSkuCode() == null || sku.getSkuCode().isBlank())
                ? String.valueOf(skuId)
                : sku.getSkuCode().trim();
        return "wms:inventory:lock:" + safeBizNo + ":" + skuCode;
    }
}

