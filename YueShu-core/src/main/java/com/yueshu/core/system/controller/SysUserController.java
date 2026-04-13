package com.yueshu.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.dto.SysUserAddDto;
import com.yueshu.core.system.domain.dto.SysUserEditDTO;
import com.yueshu.core.system.domain.dto.SysUserPersonalDataDto;
import com.yueshu.core.system.domain.dto.SysUserQueryDTO;
import com.yueshu.core.system.domain.entity.SysUserDO;
import com.yueshu.core.system.service.SysUserService;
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

    @PutMapping("/personal-data")
    @Operation(summary = "修改个人资料")
    public Result<Void> updatePersonalData(@RequestBody SysUserPersonalDataDto personalDataDto) {
        userService.updatePersonalData(personalDataDto);
        return Result.success();
    }

    @SaCheckPermission("user:view")
    @PostMapping("/list")
    @Operation(summary = "分页查询用户列表")
    public Result<PageResult<SysUserQueryDTO>> listUsers(@RequestBody PageQuery<SysUserDO> query) {
        return Result.success(userService.listUsers(query));
    }

    @SaCheckPermission("user:add")
    @PostMapping("/base-add")
    @Operation(summary = "新增用户")
    public Result<Void> addUser(@Valid @RequestBody SysUserAddDto user) {
        userService.addUser(user);
        return Result.success();
    }

    @SaCheckPermission("user:edit")
    @PutMapping("/base-update")
    @Operation(summary = "更新用户")
    public Result<Void> updateUser(@Valid @RequestBody SysUserEditDTO user) {
        userService.updateUser(user);
        return Result.success();
    }

    @SaCheckPermission("user:delete")
    @DeleteMapping("/base-delete")
    @Operation(summary = "删除用户")
    public Result<Void> deleteUser(@RequestParam List<Long> ids) {
        userService.deleteUser(ids);
        return Result.success();
    }

    @SaCheckPermission("user:add")
    @PostMapping("/{userId}/grantRoles")
    @Operation(summary = "绑定角色")
    public Result<Void> assignRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        userService.assignRoles(userId, roleIds);
        return Result.success();
    }

//    @SaCheckPermission("UserManage:reset-pwd")
    @PostMapping("/{userId}/reset-password")
    @Operation(summary = "重置密码")
    public Result<Void> resetPassword(@PathVariable Long userId) {
        userService.resetPassword(userId);
        return Result.success();
    }


    @GetMapping("/{userId}")
    @Operation(summary = "获取用户详情")
    public Result<SysUserDO> getUserById(@PathVariable Long userId) {
        return Result.success(userService.getUserById(userId));
    }
}
