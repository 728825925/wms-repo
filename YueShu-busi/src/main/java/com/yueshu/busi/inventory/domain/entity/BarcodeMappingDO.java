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
@TableName("busi_wms_barcode_mapping")
public class BarcodeMappingDO extends BaseDO<BarcodeMappingDO> {

    @TableField("barcode")
    @Meta(label = "条码", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String barcode;

    @TableField("sku_id")
    @Meta(label = "SKU", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long skuId;

    @TableField("pack_level")
    @Meta(label = "包装层级", dictCode = "barcode_pack_level", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String packLevel;

    @TableField("pack_qty")
    @Meta(label = "包装数量", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Integer packQty;

    @TableField("enabled")
    @Meta(label = "启用", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Boolean enabled;
}

