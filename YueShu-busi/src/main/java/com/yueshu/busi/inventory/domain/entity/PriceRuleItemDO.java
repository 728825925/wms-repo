package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.busi.customer.enumclass.CustomerLevel;
import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.inventory.enumclass.PriceCalcType;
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
@TableName("busi_pms_price_rule_item")
public class PriceRuleItemDO extends BaseDO<PriceRuleItemDO> {
    @TableField("rule_id")
    @Meta(label = "规则ID", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long ruleId;

    @TableField("sku_id")
    @Meta(label = "SKU", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private Long skuId;

    @TableField("customer_id")
    @Meta(label = "客户ID", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Long customerId;

    @TableField("customer_level")
    @Meta(label = "客户等级", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private CustomerLevel customerLevel;

    @TableField("settlement_type")
    @Meta(label = "结算方式", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private SettlementType settlementType;

    @TableField("calc_type")
    @Meta(label = "计算类型", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private PriceCalcType calcType;

    @TableField("price_value")
    @Meta(label = "价格值", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private BigDecimal priceValue;

    @TableField("effective_from")
    @Meta(label = "生效时间", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private LocalDateTime effectiveFrom;

    @TableField("effective_to")
    @Meta(label = "失效时间", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private LocalDateTime effectiveTo;

    @TableField("enabled")
    @Meta(label = "启用", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Boolean enabled;
}

