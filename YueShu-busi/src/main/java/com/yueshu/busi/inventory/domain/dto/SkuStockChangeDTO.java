package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkuStockChangeDTO {
    @NotNull
    private Long skuId;
    @NotNull
    private Integer changeQty;
    @NotBlank
    private String bizType;
    private String bizNo;
    private String batchNo;
}
