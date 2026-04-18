package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.PriceRuleCreateDTO;
import com.yueshu.busi.inventory.domain.dto.PriceRuleUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.PriceRuleDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/price-rule")
public class PriceRuleController extends BaseController<PriceRuleDO, PriceRuleCreateDTO, PriceRuleUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "pricing";
    }

    @Override
    public List<SFunction<PriceRuleDO, ?>> uniqueField() {
        return List.of(PriceRuleDO::getRuleName);
    }
}

