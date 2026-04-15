package com.yueshu.busi.inventory.domain.dto.sku;

import com.yueshu.busi.inventory.domain.dto.AttributeValueCreateDTO;
import com.yueshu.busi.inventory.domain.dto.ProductCreateDTO;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OneKeyGenerateSku {
    private ProductCreateDTO spu;
    private List<AttributeValueCreateDTO> spuAttrValue;
    private List<SkuCreateDTO> sku;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SkuCreateDTO {
        private String skuCode;

        private String barCode;

        private String specs;

        private Integer stockQuantity;

        private BigDecimal salePrice;

        private BigDecimal costPrice;

        private String baseUnit;

        private Long mainFileRecordId;

        private List<SkuAttrValueCreateDTO> skuAttrValue;

    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SkuAttrValueCreateDTO {
        @NotNull
        private Long attrId;
        @NotNull
        private Long attrValueId;
        private Integer sortNo;
    }
}
