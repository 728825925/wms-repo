package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.PriceRuleItemCreateDTO;
import com.yueshu.busi.inventory.domain.dto.PriceRuleItemUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.PriceRuleItemDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/price-rule-item")
public class PriceRuleItemController extends BaseController<PriceRuleItemDO, PriceRuleItemCreateDTO, PriceRuleItemUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "pricing";
    }

    @Override
    public List<SFunction<PriceRuleItemDO, ?>> uniqueField() {
        return List.of(PriceRuleItemDO::getRuleId, PriceRuleItemDO::getSkuId, PriceRuleItemDO::getCustomerId, PriceRuleItemDO::getCustomerLevel, PriceRuleItemDO::getSettlementType);
    }
}

