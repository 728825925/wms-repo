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
@TableName("busi_pms_product")
/**
 * spu_info
 */
public class ProductDO extends BaseDO<ProductDO> {

    @TableField("category_id")
    @Meta(label = "类别ID", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long categoryId;

    @TableField("brand_id")
    @Meta(label = "品牌ID", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long brandId;

    @TableField("name")
    @Meta(label = "商品名称", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String name;

//    @TableField("model_no")
//    @Meta(label = "厂家型号", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
//    private String modelNo;
}
