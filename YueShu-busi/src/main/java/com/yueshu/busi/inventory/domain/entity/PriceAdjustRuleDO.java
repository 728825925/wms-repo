package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.busi.customer.enumclass.SettlementType;
import com.yueshu.busi.inventory.enumclass.PriceAdjustType;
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
@TableName("busi_pms_price_adjust_rule")
public class PriceAdjustRuleDO extends BaseDO<PriceAdjustRuleDO> {
    @TableField("rule_name")
    @Meta(label = "规则名称", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String ruleName;

    @TableField("settlement_type")
    @Meta(label = "结算方式", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private SettlementType settlementType;

    @TableField("adjust_type")
    @Meta(label = "调整类型", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private PriceAdjustType adjustType;

    @TableField("adjust_value")
    @Meta(label = "调整值", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private BigDecimal adjustValue;

    @TableField("enabled")
    @Meta(label = "启用", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Boolean enabled;

    @TableField("effective_from")
    @Meta(label = "生效时间", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private LocalDateTime effectiveFrom;

    @TableField("effective_to")
    @Meta(label = "失效时间", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private LocalDateTime effectiveTo;
}

