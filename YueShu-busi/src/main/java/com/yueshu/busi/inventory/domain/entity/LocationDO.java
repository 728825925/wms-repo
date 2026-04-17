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
@TableName("busi_wms_location")
public class LocationDO extends BaseDO<LocationDO> {

    @TableField("warehouse_id")
    @Meta(label = "所属仓库", isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long warehouseId;

    @TableField("area_code")
    @Meta(label = "库区编码", visible = true, isAddForm = true, addRequired = true, editRequired = true, isEditForm = true)
    private String areaCode;

    @TableField("zone_code")
    @Meta(label = "分区字母", visible = true, isAddForm = true, isEditForm = true)
    private String zoneCode;

    @TableField("aisle_no")
    @Meta(label = "通道号", visible = true, isAddForm = true, isEditForm = true)
    private Integer aisleNo;

    @TableField("rack_no")
    @Meta(label = "货架号", visible = true, isAddForm = true, isEditForm = true)
    private Integer rackNo;

    @TableField("layer_no")
    @Meta(label = "层号", visible = true, isAddForm = true, isEditForm = true)
    private Integer layerNo;

    @TableField("code")
    @Meta(label = "库位编码", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String code;

    @TableField("name")
    @Meta(label = "库位名称", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String name;

    @TableField("capacity_limited")
    @Meta(label = "是否限制容量", type = "switch", visible = true, isAddForm = true, isEditForm = true)
    private Boolean capacityLimited;

    @TableField("capacity_limit_count")
    @Meta(label = "限制容量(件)", visible = true, isAddForm = true, isEditForm = true)
    private Integer capacityLimitCount;
}

