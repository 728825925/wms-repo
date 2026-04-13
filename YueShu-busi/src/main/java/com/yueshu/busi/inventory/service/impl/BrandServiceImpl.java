package com.yueshu.busi.inventory.service.impl;

import com.yueshu.busi.inventory.domain.entity.BrandDO;
import com.yueshu.busi.inventory.mapper.BrandMapper;
import com.yueshu.busi.inventory.service.BrandService;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class BrandServiceImpl extends BaseServiceImpl<BrandMapper, BrandDO> implements BrandService {
}
