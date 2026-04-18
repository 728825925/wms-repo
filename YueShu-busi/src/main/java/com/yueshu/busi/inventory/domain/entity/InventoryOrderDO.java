package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.inventory.enumclass.InventoryOrderStatus;
import com.yueshu.busi.inventory.enumclass.InventoryOrderType;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_wms_inventory_order")
public class InventoryOrderDO extends BaseDO<InventoryOrderDO> {
    @TableField("order_no")
    @Meta(label = "单据号", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true)
    private String orderNo;

    @TableField("order_type")
    @Meta(label = "单据类型", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true)
    private InventoryOrderType orderType;

    @TableField("order_status")
    @Meta(label = "单据状态", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true)
    private InventoryOrderStatus orderStatus;

    @TableField("warehouse_id")
    @Meta(label = "仓库ID", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true)
    private Long warehouseId;

    @TableField("customer_id")
    @Meta(label = "客户ID", visible = true, isSearchCondition = true, isAddForm = true)
    private Long customerId;

    @TableField("settlement_type")
    @Meta(label = "结算方式", visible = true, isSearchCondition = true, isAddForm = true)
    private SettlementType settlementType;

    @TableField("biz_no")
    @Meta(label = "业务单号", visible = true, isSearchCondition = true, isAddForm = true)
    private String bizNo;

    @TableField("total_amount")
    @Meta(label = "订单合计金额", visible = true, isSearchCondition = true, isAddForm = true)
    private BigDecimal totalAmount;

    @TableField("total_cost_amount")
    @Meta(label = "订单合计成本", visible = true, isSearchCondition = true, isAddForm = true)
    private BigDecimal totalCostAmount;

    @TableField("price_special_approve_required")
    @Meta(label = "是否价格特批", visible = true, isSearchCondition = true, isAddForm = true)
    private Boolean priceSpecialApproveRequired;

    @TableField("approved_by")
    @Meta(label = "审批人", visible = true, isSearchCondition = true, isAddForm = true)
    private String approvedBy;

    @TableField("approved_at")
    @Meta(label = "审批时间", visible = true, isSearchCondition = true, isAddForm = true)
    private LocalDateTime approvedAt;

    @TableField("executed_at")
    @Meta(label = "过账时间", visible = true, isSearchCondition = true, isAddForm = true)
    private LocalDateTime executedAt;
}

