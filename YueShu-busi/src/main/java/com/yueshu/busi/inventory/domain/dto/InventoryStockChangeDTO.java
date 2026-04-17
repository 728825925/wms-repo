package com.yueshu.busi.inventory.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryStockChangeDTO {
    /** SKU ID */
    @NotNull
    private Long skuId;
    /** 仓库 ID */
    @NotNull
    private Long warehouseId;
    /** 库位 ID */
    @NotNull
    private Long locationId;
    /** 库存变化量：正数入库，负数出库 */
    @NotNull
    private Integer changeQty;
    /** 业务类型：采购入库、退货入库、销售出库、其他出库等 */
    @NotBlank
    private String bizType;
    /** 业务单号 */
    private String bizNo;
    /** 批次号 */
    private String batchCode;
}

