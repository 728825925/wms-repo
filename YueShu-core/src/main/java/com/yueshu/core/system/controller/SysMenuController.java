package com.yueshu.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.dto.SysMenuDTO;
import com.yueshu.core.system.service.SysMenuService;
import com.yueshu.system.entity.SysMenuDO;
import com.yueshu.system.vo.RouterAdapVO;
import com.yueshu.system.vo.RouterVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/system/menu")
@Tag(name = "菜单管理", description = "菜单相关操作")
public class SysMenuController {
    @Autowired
    private SysMenuService sysMenuService;

    @SaCheckPermission("system:menu:list")
    @GetMapping("/tree-all/{roleId}")
    @Operation(summary = "获取所有菜单树")
    public Result<List<RouterVO>> getMenuTree(@PathVariable Long roleId) {
        return Result.success(sysMenuService.getAllMenuTree(roleId));
    }

    @SaCheckPermission("system:menu:list")
    @PostMapping("/list")
    @Operation(summary = "分页查询菜单列表")
    public Result<PageResult<RouterVO>> listRoles(@RequestBody PageQuery<SysMenuDO> query) {
        return Result.success(sysMenuService.listMenus(query));
    }

    @SaCheckPermission("system:menu:add")
    @PostMapping
    @Operation(summary = "新增菜单")
    public Result<Boolean> addMenu(@Valid @RequestBody SysMenuDO menu) {
        return sysMenuService.addMenu(menu);
    }

    @SaCheckPermission("system:menu:edit")
    @PutMapping
    @Operation(summary = "更新菜单")
    public Result<Boolean> updateMenu(@Valid @RequestBody SysMenuDTO menu) {
        return sysMenuService.updateMenu(menu);
    }

    @SaCheckPermission("system:menu:delete")
    @DeleteMapping("/{menuId}")
    @Operation(summary = "删除菜单")
    public Result<Boolean> deleteMenu(@PathVariable Long menuId) {
        return sysMenuService.deleteMenu(menuId);
    }

    @GetMapping("/{menuId}")
    @Operation(summary = "获取菜单详情")
    public Result<SysMenuDO> getMenuById(@PathVariable Long menuId) {
        return Result.success(sysMenuService.getMenuById(menuId));
    }

    @SaCheckPermission("system:menu:list")
    @GetMapping("/parent/{parentId}")
    @Operation(summary = "获取子菜单")
    public Result<List<SysMenuDO>> getChildrenMenus(@PathVariable Long parentId) {
        return Result.success(sysMenuService.getChildrenMenus(parentId));
    }

    @GetMapping("/route/current-user")
    @Operation(summary = "当前用户菜单路由")
    public Result<RouterAdapVO> getCurrentUserRoute() {
        List<RouterVO> sortList = sysMenuService.getCurrentUserRoute().stream().sorted(Comparator.comparing(item -> item.getMeta().getOrder())).toList();
        RouterAdapVO routerAdapVO = new RouterAdapVO(sortList, "/home");
        return Result.success(routerAdapVO);
    }
}
