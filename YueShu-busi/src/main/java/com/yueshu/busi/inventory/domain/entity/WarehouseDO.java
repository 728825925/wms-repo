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
@TableName("busi_wms_warehouse")
public class WarehouseDO extends BaseDO<WarehouseDO> {

    @TableField("code")
    @Meta(label = "仓库编码", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String code;

    @TableField("name")
    @Meta(label = "仓库名称", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String name;

    @TableField("address")
    @Meta(label = "仓库地址", visible = true, isAddForm = true, isEditForm = true)
    private String address;

    @TableField("manager")
    @Meta(label = "负责人", visible = true, isAddForm = true, isEditForm = true)
    private String manager;
}

