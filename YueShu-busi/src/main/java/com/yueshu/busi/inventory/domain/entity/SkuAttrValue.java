package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_pms_sku_attr_value")
public class SkuAttrValue extends BaseDO<SkuAttrValue> {
    @TableField("sku_id")
    @Meta(label = "SKU", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long skuId;
    @TableField("attr_id")
    @Meta(label = "属性", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long attrId;
    @TableField("attr_value_id")
    @Meta(label = "属性值", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long attrValueId;
    @TableField("sort_no")
    @Meta(label = "排序", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Integer sortNo = 0;
}
