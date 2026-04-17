package com.yueshu.busi.inventory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.busi.inventory.domain.entity.InventoryDO;
import com.yueshu.busi.inventory.domain.entity.InventoryOrderItemDO;
import com.yueshu.busi.inventory.domain.entity.LocationDO;
import com.yueshu.busi.inventory.mapper.InventoryMapper;
import com.yueshu.busi.inventory.mapper.InventoryOrderItemMapper;
import com.yueshu.busi.inventory.mapper.LocationMapper;
import com.yueshu.busi.inventory.service.LocationService;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class LocationServiceImpl extends BaseServiceImpl<LocationMapper, LocationDO> implements LocationService {

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private InventoryOrderItemMapper inventoryOrderItemMapper;


    public void baseDeleteByIds(Collection<?> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        // 1) 库存表引用检查
        Long invCount = inventoryMapper.selectCount(
                new LambdaQueryWrapper<InventoryDO>().in(InventoryDO::getLocationId, ids)
        );
        if (invCount != null && invCount > 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "库位存在库存记录，禁止删除");
        }

        // 2) 库存订单明细引用检查
        Long orderItemCount = inventoryOrderItemMapper.selectCount(
                new LambdaQueryWrapper<InventoryOrderItemDO>().in(InventoryOrderItemDO::getLocationId, ids)
        );
        if (orderItemCount != null && orderItemCount > 0) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "库位已在库存单明细中使用，禁止删除");
        }

        super.baseDeleteByIds(ids);
    }
}

