package com.yueshu.busi.inventory.domain.dto;

import com.yueshu.busi.customer.enumclass.SettlementType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class InventoryOrderExchangeCreateDTO {
    @NotNull
    private Long warehouseId;

    /** 客户ID（换货关联的客户） */
    private Long customerId;
    /** 结算方式 */
    private SettlementType settlementType;

    private String remark;

    /** 旧货入库（RETURN_IN）明细：changeQty 为正数 */
    @NotEmpty
    @Valid
    private List<InventoryOrderExchangeItemCreateDTO> itemsIn;

    /** 新货出库（SALE_OUT）明细：changeQty 为正数 */
    @NotEmpty
    @Valid
    private List<InventoryOrderExchangeItemCreateDTO> itemsOut;
}

