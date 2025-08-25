package com.yueshu.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.dto.SysUserAddDto;
import com.yueshu.core.system.domain.dto.SysUserEditDTO;
import com.yueshu.core.system.domain.dto.SysUserQueryDTO;
import com.yueshu.core.system.service.SysUserService;
import com.yueshu.system.entity.SysUserDO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/user")
@Tag(name = "用户管理", description = "用户相关操作")
public class SysUserController {
    @Autowired
    private SysUserService userService;

    @SaCheckPermission("system:user:list")
    @PostMapping("/list")
    @Operation(summary = "分页查询用户列表")
    public Result<PageResult<SysUserQueryDTO>> listUsers(@RequestBody PageQuery<SysUserDO> query) {
        return Result.success(userService.listUsers(query));
    }

//    @SaCheckPermission("system:user:add")
    @PostMapping
    @Operation(summary = "新增用户")
    public Result<Void> addUser(@Valid @RequestBody SysUserAddDto user) {
        userService.addUser(user);
        return Result.success();
    }

//    @SaCheckPermission("system:user:edit")
    @PutMapping
    @Operation(summary = "更新用户")
    public Result<Void> updateUser(@Valid @RequestBody SysUserEditDTO user) {
        userService.updateUser(user);
        return Result.success();
    }

//    @SaCheckPermission("system:user:delete")
    @DeleteMapping
    @Operation(summary = "删除用户")
    public Result<Void> deleteUser(@RequestParam List<Long> userId) {
        userService.deleteUser(userId);
        return Result.success();
    }

    @SaCheckPermission("system:user:assign")
    @PostMapping("/{userId}/assign")
    @Operation(summary = "分配角色")
    public Result<Void> assignRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        userService.assignRoles(userId, roleIds);
        return Result.success();
    }

    @SaCheckPermission("system:user:reset-pwd")
    @PostMapping("/{userId}/reset-password")
    @Operation(summary = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long userId) {
        userService.resetPassword(userId);
        return Result.success();
    }

    @SaCheckPermission("system:user:lock")
    @PostMapping("/{userId}/lock")
    @Operation(summary = "锁定/解锁用户")
    public Result<Void> toggleLock(@PathVariable Long userId) {
        userService.toggleLock(userId);
        return Result.success();
    }

    @GetMapping("/{userId}")
    @Operation(summary = "获取用户详情")
    public Result<SysUserDO> getUserById(@PathVariable Long userId) {
        return Result.success(userService.getUserById(userId));
    }
}
