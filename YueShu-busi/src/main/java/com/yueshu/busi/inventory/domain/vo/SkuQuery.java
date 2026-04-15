package com.yueshu.busi.inventory.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SkuQuery {
    private Long id;

    private String productName;

    private String brandName;

    private String categoryName;

    private Long productId;

    private String skuCode;

    private String barCode;

    private String specs;

    private String spuValue;

    private Integer stockQuantity;

    private BigDecimal salePrice;

    private BigDecimal costPrice;

    private String baseUnit;

    private Long mainFileRecordId;

    private String mainPicturePath;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;
}
