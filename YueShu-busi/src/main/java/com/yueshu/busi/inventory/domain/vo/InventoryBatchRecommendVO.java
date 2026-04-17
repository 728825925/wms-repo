package com.yueshu.busi.inventory.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryBatchRecommendVO {
    private String batchCode;
    private Integer availableQty;
    private String strategy;
    /** 批次过期日期（有则优先用于 FEFO 展示） */
    private LocalDate expiryDate;
    /** 该库存批次记录的入库时间/建档时间（用于 FIFO 展示） */
    private LocalDateTime inboundTime;
}

