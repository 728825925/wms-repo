package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_pms_stock_batch")
public class StockBatchDO extends BaseDO<StockBatchDO> {

    @TableField("sku_id")
    @Meta(label = "SKU ID", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long skuId;

    @TableField("batch_no")
    @Meta(label = "批次号", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String batchNo;

    @TableField("quantity")
    @Meta(label = "批次数量", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Integer quantity;

    @TableField("unit_cost")
    @Meta(label = "批次单位成本", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private BigDecimal unitCost;

    @TableField("production_date")
    @Meta(label = "生产日期", visible = true, isAddForm = true, isEditForm = true)
    private LocalDate productionDate;

    @TableField("expiry_date")
    @Meta(label = "过期日期", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private LocalDate expiryDate;
}
