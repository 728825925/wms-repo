package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockRecordUpdateDTO {
    @NotNull
    private Long id;
    @NotNull
    private Long skuId;
    private Long batchId;
    @NotBlank
    private String bizType;
    @NotNull
    private Integer changeQty;
    private Integer afterQty;
    private String bizNo;
}
