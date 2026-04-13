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

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    public Result<Map<String, Map<String, String>>> listByTypeCode(@RequestParam List<String> typeCode) {
        Map<String, List<DictItemDO>> stringListMap = dictItemService.listByTypeCodes(typeCode);
        stringListMap.forEach((k, v) -> {
            v.sort(Comparator.comparing(DictItemDO::getSort));
        });
//        Map<String, Map<String, String>> collect = stringListMap.entrySet().stream().collect(Collectors.toMap(
//                Map.Entry::getKey,
//                kv -> kv.getValue().stream().collect(
//                        Collectors.toMap(
//                                DictItemDO::getItemValue,
//                                DictItemDO::getItemName))
//        ));

        Map<String, Map<String, String>> collect = stringListMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        kv -> kv.getValue().stream()
                                .collect(Collectors.toMap(
                                        DictItemDO::getItemValue,
                                        DictItemDO::getItemName,
                                        (v1, v2) -> v1,
                                        LinkedHashMap::new
                                )),
                        (v1, v2) -> v1,
                        LinkedHashMap::new
                ));

        return Result.success(collect);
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