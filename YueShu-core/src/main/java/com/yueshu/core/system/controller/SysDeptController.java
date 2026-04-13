package com.yueshu.core.system.controller;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import com.yueshu.core.system.domain.dto.SysDeptCreateDTO;
import com.yueshu.core.system.domain.dto.SysDeptUpdateDTO;
import com.yueshu.core.system.domain.entity.SysDeptDO;
import com.yueshu.core.system.domain.vo.DeptTreeVO;
import com.yueshu.core.system.service.SysDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/dept")
@Tag(name = "部门管理", description = "部门相关操作")
public class SysDeptController extends BaseController<SysDeptDO, SysDeptCreateDTO, SysDeptUpdateDTO> {

    @Autowired
    private SysDeptService deptService;

    @Override
    public String getPermissionPrefix() {
        return "dept";
    }

    @Override
    public List<SFunction<SysDeptDO, ?>> uniqueField() {
        return List.of(SysDeptDO::getDeptName);
    }

    @GetMapping("/tree")
    @Operation(summary = "查询当前部门树")
    public Result<List<DeptTreeVO>> getDeptTree() {
        return Result.success(deptService.getDeptTree());
    }

    @DeleteMapping("/delete/{deptId}")
    @Operation(summary = "删除部门")
    public Result<Void> deleteDept(@PathVariable Long deptId) {
        deptService.deleteDept(deptId);
        return Result.success();
    }
}
