package com.yueshu.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.dto.SysRoleDTO;
import com.yueshu.core.system.service.SysRoleService;
import com.yueshu.system.entity.SysRoleDO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/role")
@Tag(name = "角色管理", description = "角色相关操作")
public class SysRoleController {
    @Autowired
    private SysRoleService roleService;

    @SaCheckPermission("system:role:list")
    @PostMapping("/list")
    @Operation(summary = "分页查询角色列表")
    public Result<PageResult<SysRoleDO>> listRoles(@RequestBody PageQuery<SysRoleDO> query) {
        return Result.success(roleService.listRoles(query));
    }

//    @SaCheckPermission("system:role:list")
    @GetMapping("/all")
    @Operation(summary = "获取所有角色")
    public Result<List<SysRoleDO>> getAllRoles() {
        return Result.success(roleService.listRoles());
    }

    //    @SaCheckPermission("system:role:add")
    @PostMapping
    @Operation(summary = "新增角色")
    public Result<Void> addRole(@Valid @RequestBody SysRoleDTO role) {
        roleService.addRole(role);
        return Result.success();
    }

    //    @SaCheckPermission("system:role:edit")
    @PutMapping
    @Operation(summary = "更新角色")
    public Result<Void> updateRole(@Valid @RequestBody SysRoleDTO role) {
        roleService.updateRole(role);
        return Result.success();
    }

    @SaCheckPermission("system:role:delete")
    @DeleteMapping
    @Operation(summary = "删除角色")
    public Result<Void> deleteRole(@RequestParam List<Long> roleId) {
        roleService.deleteRole(roleId);
        return Result.success();
    }

    @SaCheckPermission("system:role:assign")
    @PostMapping("/{roleId}/assign")
    @Operation(summary = "分配权限")
    public Result<Void> assignPermissions(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        roleService.assignPermissions(roleId, menuIds);
        return Result.success();
    }

    @GetMapping("/{roleId}")
    @Operation(summary = "获取角色详情")
    public Result<SysRoleDO> getRoleById(@PathVariable Long roleId) {
        return Result.success(roleService.getRoleById(roleId));
    }

    @SaCheckPermission("system:role:assign")
    @GetMapping("/{roleId}/menus")
    @Operation(summary = "获取角色已分配的菜单")
    public Result<List<Long>> getRoleMenus(@PathVariable Long roleId) {
        return Result.success(roleService.getRoleMenus(roleId));
    }

    @SaCheckPermission("system:role:setting")
    @PostMapping("/grantPermissions/{roleId}")
    @Operation(summary = "获取角色已分配的菜单")
    public Result<List<Long>> grantPermissions(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        roleService.grantPermissions(roleId, menuIds);
        return Result.success();
    }
}
