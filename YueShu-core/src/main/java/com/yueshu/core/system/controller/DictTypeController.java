package com.yueshu.core.system.controller;

import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.entity.DictTypeDO;
import com.yueshu.core.system.service.DictTypeService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/dict/type")
public class DictTypeController {
    @Autowired
    private DictTypeService dictTypeService;

    @PostMapping("/list")
    @Operation(summary = "分页查询字典列表")
    public Result<PageResult<DictTypeDO>> listAll(@RequestBody PageQuery<DictTypeDO> query) {
        return Result.success(dictTypeService.listDictType(query));
    }

    @GetMapping("/{id}")
    public Result<DictTypeDO> getById(@PathVariable Long id) {
        return Result.success(dictTypeService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody DictTypeDO type) {
        dictTypeService.add(type);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody DictTypeDO type) {
        dictTypeService.update(type);
        return Result.success();
    }

    @DeleteMapping
    public Result<Void> delete(@RequestParam List<Long> id) {
        dictTypeService.delete(id);
        return Result.success();
    }
} 