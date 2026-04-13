package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_pms_spu_attr_value")
public class SpuAttrValue extends BaseDO<SpuAttrValue> {
    @TableField("spu_id")
    @Meta(label = "spu", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long spuId;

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
