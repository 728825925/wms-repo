package com.yueshu.busi.inventory.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.busi.inventory.domain.dto.StockRecordCreateDTO;
import com.yueshu.busi.inventory.domain.dto.StockRecordUpdateDTO;
import com.yueshu.busi.inventory.domain.entity.StockRecordDO;
import com.yueshu.core.system.domain.base.BaseController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inventory/stock-record")
public class StockRecordController extends BaseController<StockRecordDO, StockRecordCreateDTO, StockRecordUpdateDTO> {
    @Override
    public String getPermissionPrefix() {
        return "inventory:stock-record";
    }

    @Override
    public List<SFunction<StockRecordDO, ?>> uniqueField() {
        return List.of();
    }
}
