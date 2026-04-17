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
@TableName("busi_wms_inventory")
public class InventoryDO extends BaseDO<InventoryDO> {

    @TableField("sku_id")
    @Meta(label = "SKU", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long skuId;

    @TableField("warehouse_id")
    @Meta(label = "仓库", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long warehouseId;

    @TableField("location_id")
    @Meta(label = "库位", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Long locationId;

    @TableField("quantity")
    @Meta(label = "库存数量", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Integer quantity;

    @TableField("locked_quantity")
    @Meta(label = "锁定数量", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Integer lockedQuantity;

    @TableField("batch_code")
    @Meta(label = "批次号", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private String batchCode;
}

