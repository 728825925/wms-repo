package com.yueshu.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.service.SysDeptService;
import com.yueshu.system.entity.SysDeptDO;
import com.yueshu.system.vo.DeptTreeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/dept")
@Tag(name = "部门管理", description = "部门相关操作")
public class SysDeptController {
    @Autowired
    private SysDeptService deptService;

    @SaCheckPermission("system:dept:list")
    @GetMapping("/tree")
    @Operation(summary = "获取部门树")
    public Result<List<DeptTreeVO>> getDeptTree() {
        return Result.success(deptService.getDeptTree());
    }

    @SaCheckPermission("system:dept:list")
    @PostMapping("/list")
    @Operation(summary = "分页查询部门列表")
    public Result<PageResult<SysDeptDO>> listDepts(@RequestBody PageQuery<SysDeptDO> query) {
        return Result.success(deptService.listDepts(query));
    }

    @SaCheckPermission("system:dept:list")
    @GetMapping("/all")
    @Operation(summary = "获取所有部门")
    public Result<List<SysDeptDO>> getAllDepts() {
        return Result.success(deptService.listDepts());
    }

    @SaCheckPermission("system:dept:add")
    @PostMapping
    @Operation(summary = "新增部门")
    public Result<Void> addDept(@Valid @RequestBody SysDeptDO dept) {
        return deptService.addDept(dept);
    }

    @SaCheckPermission("system:dept:edit")
    @PutMapping
    @Operation(summary = "更新部门")
    public Result<Void> updateDept(@Valid @RequestBody SysDeptDO dept) {
        return deptService.updateDept(dept);
    }

    @SaCheckPermission("system:dept:delete")
    @DeleteMapping("/{deptId}")
    @Operation(summary = "删除部门")
    public Result<Void> deleteDept(@PathVariable Long deptId) {
        return deptService.deleteDept(deptId);
    }

    @GetMapping("/{deptId}")
    @Operation(summary = "获取部门详情")
    public Result<SysDeptDO> getDeptById(@PathVariable Long deptId) {
        return Result.success(deptService.getDeptById(deptId));
    }

    @SaCheckPermission("system:dept:list")
    @GetMapping("/parent/{parentId}")
    @Operation(summary = "获取子部门")
    public Result<List<SysDeptDO>> getChildrenDepts(@PathVariable Long parentId) {
        return Result.success(deptService.getChildrenDepts(parentId));
    }

    @SaCheckPermission("system:dept:list")
    @GetMapping("/{deptId}/users")
    @Operation(summary = "获取部门下的用户")
    public Result<List<SysDeptDO>> getDeptUsers(@PathVariable Long deptId) {
        return Result.success(deptService.getDeptUsers(deptId));
    }
}
