package com.yueshu.busi.inventory.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StockRecordOrderVO {
    private Long id;
    private Long skuId;
    private String skuCode;
    private String barCode;
    private String productName;
    private String specs;
    private Long locationId;
    private String locationCode;
    private String locationName;
    private String batchCode;
    private String bizType;
    private Integer changeQty;
    private Integer afterQty;
    private String bizNo;
    private LocalDateTime createTime;
}

