package com.yueshu.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.dto.SysRoleDTO;
import com.yueshu.core.system.domain.dto.SysRoleUpdateDTO;
import com.yueshu.core.system.domain.entity.SysRoleDO;
import com.yueshu.core.system.service.SysRoleService;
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

    @SaCheckPermission("role:view")
    @PostMapping("/base-list")
    @Operation(summary = "分页查询角色列表")
    public Result<PageResult<SysRoleDO>> listRoles(@RequestBody PageQuery<SysRoleDO> query) {
        return Result.success(roleService.listRoles(query));
    }

    @SaCheckPermission("role:view")
    @GetMapping("/all")
    @Operation(summary = "获取所有角色")
    public Result<List<SysRoleDO>> getAllRoles() {
        return Result.success(roleService.listRoles());
    }

    @SaCheckPermission("role:add")
    @PostMapping("/base-add")
    @Operation(summary = "新增角色")
    public Result<Void> addRole(@Valid @RequestBody SysRoleDTO role) {
        roleService.addRole(role);
        return Result.success();
    }

    @SaCheckPermission("role:edit")
    @PutMapping("/base-update")
    @Operation(summary = "更新角色")
    public Result<Void> updateRole(@Valid @RequestBody SysRoleUpdateDTO role) {
        roleService.updateRole(role);
        return Result.success();
    }

    @SaCheckPermission("role:delete")
    @DeleteMapping("/base-delete")
    @Operation(summary = "删除角色")
    public Result<Void> deleteRole(@RequestParam List<Long> ids) {
        roleService.deleteRole(ids);
        return Result.success();
    }


    @SaCheckPermission("role:edit")
    @PostMapping("/grantPermissions/{roleId}")
    @Operation(summary = "保存角色已分配的菜单")
    public Result<List<Long>> grantPermissions(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        roleService.grantPermissions(roleId, menuIds);
        return Result.success();
    }
}
