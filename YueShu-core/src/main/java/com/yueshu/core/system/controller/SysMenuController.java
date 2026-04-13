package com.yueshu.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckEL;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.base.BaseController;
import com.yueshu.core.system.domain.dto.SysMenuDTO;
import com.yueshu.core.system.domain.entity.SysMenuDO;
import com.yueshu.core.system.domain.vo.MenuTreeVO;
import com.yueshu.core.system.service.SysMenuService;
import com.yueshu.core.system.service.impl.SysMenuServiceI;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/menu")
@Tag(name = "菜单管理", description = "菜单相关操作")
public class SysMenuController extends BaseController<SysMenuDO, SysMenuDTO, SysMenuDTO> {
    @Override
    public String getPermissionPrefix() {
        return "menu";
    }

    @Override
    public List<SFunction<SysMenuDO, ?>> uniqueField() {
        return List.of(SysMenuDO::getTitle);
    }

    @Autowired
    private SysMenuService sysMenuService;
    @Autowired
    private SysMenuServiceI serviceI;

    @GetMapping("/init")
    @Operation(summary = "初始化菜单")
    public Result init() {
        serviceI.addPerms();
        return Result.success();
    }

    @GetMapping("/tree")
    @Operation(summary = "根据token获取用户拥有的菜单树")
    public Result<List<MenuTreeVO>> getCurrentMenu() {
        return Result.success(sysMenuService.getCurrentMenu());
    }

    @GetMapping("/permission/{roleId}")
    @Operation(summary = "根据角色查看自己有的菜单树")
    public Result<Map<String,Object>> getTenantMenuAndHasPerm(@PathVariable Long roleId) {
        return Result.success(sysMenuService.getTenantMenuAndHasPerm(roleId));
    }

    @DeleteMapping("/base-delete")
    @SaCheckEL("stp.checkPermission(this.getPermissionPrefix()+':delete')")
    @Operation(summary = "删除菜单")
    @Override
    public Result<Void> deleteByIds(@RequestParam List<Long> ids) {
        sysMenuService.deleteMenu(ids);
        return Result.success();
    }

}
