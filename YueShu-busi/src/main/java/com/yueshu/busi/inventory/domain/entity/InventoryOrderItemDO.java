package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_wms_inventory_order_item")
public class InventoryOrderItemDO extends BaseDO<InventoryOrderItemDO> {
    @TableField("order_id")
    @Meta(label = "订单ID", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true)
    private Long orderId;

    @TableField("sku_id")
    @Meta(label = "SKU ID", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true)
    private Long skuId;

    @TableField("location_id")
    @Meta(label = "库位ID", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true)
    private Long locationId;

    @TableField("change_qty")
    @Meta(label = "库存变化量", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true)
    private Integer changeQty;

    @TableField("batch_code")
    @Meta(label = "批次号", visible = true, isSearchCondition = true, isAddForm = true)
    private String batchCode;

    @TableField("unit_price")
    @Meta(label = "业务单价", visible = true, isSearchCondition = true, isAddForm = true)
    private BigDecimal unitPrice;

    @TableField("amount")
    @Meta(label = "业务金额", visible = true, isSearchCondition = true, isAddForm = true)
    private BigDecimal amount;

    @TableField("unit_cost")
    @Meta(label = "单位成本", visible = true, isSearchCondition = true, isAddForm = true)
    private BigDecimal unitCost;

    @TableField("cost_amount")
    @Meta(label = "成本金额", visible = true, isSearchCondition = true, isAddForm = true)
    private BigDecimal costAmount;

    @TableField("price_source")
    @Meta(label = "定价来源", visible = true, isSearchCondition = true, isAddForm = true)
    private String priceSource;

    @TableField("matched_rule_id")
    @Meta(label = "命中规则ID", visible = true, isSearchCondition = true, isAddForm = true)
    private Long matchedRuleId;
}

