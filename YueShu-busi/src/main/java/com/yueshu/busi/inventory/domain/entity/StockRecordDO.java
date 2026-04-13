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
@TableName("busi_pms_stock_record")
public class StockRecordDO extends BaseDO<StockRecordDO> {

    @TableField("sku_id")
    @Meta(label = "SKU ID", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long skuId;

    @TableField("batch_id")
    @Meta(label = "批次ID", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Long batchId;

    @TableField("biz_type")
    @Meta(label = "业务类型", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String bizType;

    @TableField("change_qty")
    @Meta(label = "变动数量", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Integer changeQty;

    @TableField("after_qty")
    @Meta(label = "变更后数量", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Integer afterQty;

    @TableField("biz_no")
    @Meta(label = "业务单号", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private String bizNo;
}
