package com.yueshu.busi.inventory.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.busi.inventory.enumclass.PriceRuleType;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@TableName("busi_pms_price_rule")
public class PriceRuleDO extends BaseDO<PriceRuleDO> {
    @TableField("rule_name")
    @Meta(label = "规则名称", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private String ruleName;

    @TableField("rule_type")
    @Meta(label = "规则类型", visible = true, isSearchCondition = true, isAddForm = true, addRequired = true, isEditForm = true, editRequired = true)
    private PriceRuleType ruleType;

    @TableField("priority")
    @Meta(label = "优先级", visible = true, isSearchCondition = true, isAddForm = true, isEditForm = true)
    private Integer priority;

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

