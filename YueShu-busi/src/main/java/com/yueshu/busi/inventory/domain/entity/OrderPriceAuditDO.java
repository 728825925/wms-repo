package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_wms_order_price_audit")
public class OrderPriceAuditDO extends BaseDO<OrderPriceAuditDO> {
    @TableField("order_id")
    @Meta(label = "订单ID", visible = true, isSearchCondition = true, isAddForm = true)
    private Long orderId;

    @TableField("order_item_id")
    @Meta(label = "订单明细ID", visible = true, isSearchCondition = true, isAddForm = true)
    private Long orderItemId;

    @TableField("sku_id")
    @Meta(label = "SKU ID", visible = true, isSearchCondition = true, isAddForm = true)
    private Long skuId;

    @TableField("customer_id")
    @Meta(label = "客户ID", visible = true, isSearchCondition = true, isAddForm = true)
    private Long customerId;

    @TableField("input_unit_price")
    @Meta(label = "输入单价", visible = true, isSearchCondition = true, isAddForm = true)
    private BigDecimal inputUnitPrice;

    @TableField("bottom_line_price")
    @Meta(label = "底线价", visible = true, isSearchCondition = true, isAddForm = true)
    private BigDecimal bottomLinePrice;

    @TableField("audit_status")
    @Meta(label = "特批状态", visible = true, isSearchCondition = true, isAddForm = true)
    private String auditStatus;

    @TableField("audit_by")
    @Meta(label = "审批人", visible = true, isSearchCondition = true, isAddForm = true)
    private String auditBy;

    @TableField("audit_time")
    @Meta(label = "审批时间", visible = true, isSearchCondition = true, isAddForm = true)
    private LocalDateTime auditTime;

    @TableField("audit_remark")
    @Meta(label = "审批备注", visible = true, isSearchCondition = true, isAddForm = true)
    private String auditRemark;
}

