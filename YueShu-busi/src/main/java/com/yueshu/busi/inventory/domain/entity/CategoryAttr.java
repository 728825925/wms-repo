package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * 分类-属性 中间表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_pms_category_attr")
public class CategoryAttr extends BaseDO<CategoryAttr> {
    @TableField("category_id")
    @Meta(label = "分类id", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long categoryId;

    @TableField("attr_id")
    @Meta(label = "规格项ID")
    private Long attrId;

    @TableField("sort_no")
    @Meta(label = "排序号", visible = true, isAddForm = true, isEditForm = true)
    private Integer sortNo;
}
