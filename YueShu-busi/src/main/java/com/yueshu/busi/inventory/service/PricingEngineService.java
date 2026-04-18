package com.yueshu.busi.inventory.service;

import com.yueshu.busi.inventory.domain.dto.PricingQuoteDTO;
import com.yueshu.busi.inventory.domain.vo.PricingQuoteVO;

public interface PricingEngineService {
    PricingQuoteVO quote(PricingQuoteDTO dto);
}

