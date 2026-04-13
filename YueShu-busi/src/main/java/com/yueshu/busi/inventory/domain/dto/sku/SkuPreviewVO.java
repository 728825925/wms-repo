//package com.yueshu.busi.inventory.domain.dto.sku;
//
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.NotNull;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//import java.math.BigDecimal;
//import java.util.List;
//
//@Data
//public class SkuPreviewVO {
//    private SpuPreview spu;
//    private List<SkuPreview> sku;
//
//    @Data
//    @NoArgsConstructor
//    @AllArgsConstructor
//    public static class SpuPreview {
//        @NotNull
//        private Long categoryId;
//        @NotNull
//        private Long brandId;
//        @NotBlank
//        private String name;
//        private List<AttributeValuePreview> spuInfo;
//    }
//
//    @Data
//    @NoArgsConstructor
//    @AllArgsConstructor
//    public static class AttributeValuePreview {
//        @NotNull
//        private Long attrId;
//        @NotBlank
//        private String valueText;
//        private String attrName;
//        private Integer sortNo;
//        private Long attrValueId;
//    }
//
//    @Data
//    @NoArgsConstructor
//    @AllArgsConstructor
//    public static class SkuPreview {
//        private String baseUnit;
//
//        private Long mainFileRecordId;
//
//        private String skuCode;
//
//        private String barCode;
//
//        private String specs;
//
//        private Integer stockQuantity;
//
//        private BigDecimal price;
//
//        private List<AttributeValuePreview> skuInfo;
//    }
//}
