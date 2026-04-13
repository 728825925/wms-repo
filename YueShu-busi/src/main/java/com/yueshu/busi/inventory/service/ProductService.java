package com.yueshu.busi.inventory.service;

import com.yueshu.busi.inventory.domain.dto.sku.OneKeyGenerateSku;
import com.yueshu.busi.inventory.domain.entity.ProductDO;
import com.yueshu.core.system.domain.base.BaseService;

public interface ProductService extends BaseService<ProductDO> {

    void oneKeyGenerateSpuAndSku(OneKeyGenerateSku oneKeyGenerateSku);
}
