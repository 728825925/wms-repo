package com.yueshu.busi.inventory.service;

import com.yueshu.busi.inventory.domain.dto.CategoryAndBrandVO;
import com.yueshu.busi.inventory.domain.entity.Sku;
import com.yueshu.busi.inventory.domain.entity.SpuAttrValue;
import com.yueshu.busi.inventory.domain.vo.SkuAttrValueVO;
import com.yueshu.busi.inventory.domain.vo.SkuQuery;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.domain.base.BaseService;

import java.util.List;

public interface SkuService extends BaseService<Sku> {
    void bindMainImage(Long skuId, Long fileRecordId);

    void changeStock(Long skuId, Integer changeQty, String bizType, String bizNo, String batchNo);

    CategoryAndBrandVO getCategoryAndBrand();

    PageResult<SkuQuery> querySku(PageQuery<Sku> query,
                                  Long categoryId,
                                  List<Long> brandIds,
                                  String productName,
                                  String barCode,
                                  Long stockQuantityBegin, Long stockQuantityEnd);

    List<SpuAttrValue> getSpuValueBySpuIds(List<Long> spuIds);

    List<SkuAttrValueVO> getSkuValueBySkuIds(List<Long> skuIds);

    void batchDeleteCascade(List<Long> skuIds);
}
