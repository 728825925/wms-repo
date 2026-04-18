package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.PriceAdjustRuleCreateDTO;
import com.yueshu.busi.inventory.domain.dto.PriceAdjustRuleUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.PriceAdjustRuleDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/price-adjust-rule")
public class PriceAdjustRuleController extends BaseController<PriceAdjustRuleDO, PriceAdjustRuleCreateDTO, PriceAdjustRuleUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "pricing";
    }

    @Override
    public List<SFunction<PriceAdjustRuleDO, ?>> uniqueField() {
        return List.of(PriceAdjustRuleDO::getRuleName, PriceAdjustRuleDO::getSettlementType);
    }
}

