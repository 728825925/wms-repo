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
@TableName("busi_pms_attribute_value")
public class AttributeValue extends BaseDO<AttributeValue> {
    @TableField("attr_id")
    @Meta(label = "规格项ID")
    private Long attrId;

    @TableField("value_text")
    @Meta(label = "规格值", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String valueText;

    @TableField("sort_no")
    @Meta(label = "排序号", visible = true, isAddForm = true, isEditForm = true)
    private Integer sortNo;
}
