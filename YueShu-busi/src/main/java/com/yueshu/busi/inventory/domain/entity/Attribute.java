package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.busi.inventory.enumclass.AttrType;
import com.yueshu.busi.inventory.enumclass.AttrUse;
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
@TableName("busi_pms_attribute")
public class Attribute extends BaseDO<Attribute> {
    @TableField("attr_name")
    @Meta(label = "规格项名称", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String attrName;

    @TableField("input_type")
    @Meta(label = "输入类型", dictCode = "attr_type", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true)
    private AttrType inputType;

    @TableField("required_flag")
    @Meta(label = "是否必填", type = "switch", visible = true, isAddForm = true, isEditForm = true)
    private Boolean requiredFlag;

    @TableField("attr_use")
    @Meta(label = "参数作用", dictCode = "attr_use", visible = true, isAddForm = true, isEditForm = true)
    private AttrUse attrUse;

    @TableField("sort_no")
    @Meta(label = "排序号", visible = true, isAddForm = true, isEditForm = true)
    private Integer sortNo;
}
