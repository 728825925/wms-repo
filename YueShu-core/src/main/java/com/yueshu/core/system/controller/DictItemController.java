package com.yueshu.core.system.controller;

import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.dto.DictItemDTO;
import com.yueshu.core.system.domain.entity.DictItemDO;
import com.yueshu.core.system.service.DictItemService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/dict/item")
public class DictItemController {
    @Autowired
    private DictItemService dictItemService;

    @PostMapping("/list")
    @Operation(summary = "分页查询字典项")
    public Result<PageResult<DictItemDO>> list(@RequestBody PageQuery<DictItemDO> query) {
        return Result.success(dictItemService.listDictItem(query));
    }

    @GetMapping("/list/codes")
    public Result<Map<String, List<DictItemDO>>> listByTypeCode(@RequestParam List<String> typeCode) {
        return Result.success(dictItemService.listByTypeCodes(typeCode));
    }

    @PostMapping
    public Result<Void> add(@RequestBody DictItemDTO item) {
        dictItemService.add(item);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody DictItemDTO item) {
        dictItemService.update(item);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> delete(@RequestParam List<Long> id) {
        dictItemService.delete(id);
        return Result.success();
    }
} 