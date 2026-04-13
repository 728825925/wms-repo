package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * 商品类别（支持无限层级）
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_pms_category")
public class CategoryDO extends BaseDO<CategoryDO> {

//    @TableField("parent_id")
//    @Meta(label = "父分类ID", visible = true, isAddForm = true, isEditForm = true)
//    private Long parentId;

    @TableField("name")
    @Meta(label = "分类名称", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String name;

//    @TableField("level")
//    @Meta(label = "层级", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
//    private Integer level;
}
