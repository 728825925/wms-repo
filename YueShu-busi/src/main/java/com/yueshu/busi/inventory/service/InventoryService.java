package com.yueshu.busi.inventory.service;

import com.yueshu.busi.inventory.domain.dto.InventorySkuLocationBindDTO;
import com.yueshu.busi.inventory.domain.dto.InventoryStockChangeDTO;
import com.yueshu.busi.inventory.domain.entity.InventoryDO;
import com.yueshu.busi.inventory.domain.dto.InventoryBatchRecommendDTO;
import com.yueshu.busi.inventory.domain.vo.InventoryBatchRecommendVO;
import com.yueshu.core.system.domain.base.BaseService;

import java.util.List;

public interface InventoryService extends BaseService<InventoryDO> {
    /** SKU 绑定库位（若不存在库存记录则初始化为 0） */
    void bindSkuToLocation(InventorySkuLocationBindDTO dto);

    /** 按仓库+库位执行库存出入库，并同步 SKU 汇总库存 */
    void changeStock(InventoryStockChangeDTO dto);

    /** 出库单提交后锁定库存（不扣减 quantity，仅增加 locked_quantity） */
    void lockStock(InventoryStockChangeDTO dto);

    /** 出库单驳回/作废后释放锁定库存 */
    void releaseLockedStock(InventoryStockChangeDTO dto);

    /** 出库执行时从锁定库存扣减并记流水 */
    void consumeLockedStock(InventoryStockChangeDTO dto);

    /** 出库批次推荐（FIFO/FEFO） */
    InventoryBatchRecommendVO recommendOutboundBatch(InventoryBatchRecommendDTO dto);

    /**
     * 出库批次推荐列表（FIFO/FEFO）：
     * 返回按策略排序后的多个批次，累计可用量覆盖 requiredQty（不足则抛异常）。
     */
    List<InventoryBatchRecommendVO> recommendOutboundBatches(InventoryBatchRecommendDTO dto);

    /** 指定批次的可用量：quantity - lockedQuantity（小于等于0返回0） */
    Integer getAvailableOutboundBatchQty(Long skuId, Long warehouseId, Long locationId, String batchCode);
}

