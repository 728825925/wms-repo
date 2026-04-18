package com.yueshu.busi.inventory.domain.dto;

import com.yueshu.busi.inventory.enumclass.PriceRuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PriceRuleUpdateDTO {
    @NotNull
    private Long id;
    @NotBlank
    private String ruleName;
    @NotNull
    private PriceRuleType ruleType;
    private Integer priority;
    private Boolean enabled;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
}

