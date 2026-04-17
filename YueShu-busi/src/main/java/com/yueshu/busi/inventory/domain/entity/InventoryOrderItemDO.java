package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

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
}

