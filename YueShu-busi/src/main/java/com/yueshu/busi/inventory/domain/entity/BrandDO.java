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
@TableName("busi_pms_brand")
public class BrandDO extends BaseDO<BrandDO> {

    @TableField("name")
    @Meta(label = "品牌名称", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String name;

    @TableField("logo")
    @Meta(label = "品牌Logo", visible = true, isAddForm = true, isEditForm = true)
    private String logo;

    @TableField("brand_code")
    @Meta(label = "品牌编码", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String brandCode;
}
