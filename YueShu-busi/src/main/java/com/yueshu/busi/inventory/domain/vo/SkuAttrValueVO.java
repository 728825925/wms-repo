package com.yueshu.busi.inventory.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SkuAttrValueVO {
    private Long skuId;
    private Long attrId;
    private Long attrValueId;
    private String value;
    private Integer sortNo;
}
