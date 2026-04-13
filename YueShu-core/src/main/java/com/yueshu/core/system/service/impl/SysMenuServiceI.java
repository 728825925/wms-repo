package com.yueshu.core.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import com.yueshu.core.system.domain.dto.SysMenuDTO;
import com.yueshu.core.system.domain.entity.SysMenuDO;
import com.yueshu.core.system.domain.entity.SysRoleDO;
import com.yueshu.core.system.domain.entity.SysRoleMenuDO;
import com.yueshu.core.system.domain.entity.SysUserRoleDO;
import com.yueshu.core.system.domain.vo.MenuTreeVO;
import com.yueshu.core.system.enumclass.MenuScope;
import com.yueshu.core.system.enumclass.MenuType;
import com.yueshu.core.system.mapper.SysMenuMapper;
import com.yueshu.core.system.mapper.SysRoleMapper;
import com.yueshu.core.system.mapper.SysRoleMenuMapper;
import com.yueshu.core.system.mapper.SysUserRoleMapper;
import com.yueshu.core.system.service.SysMenuService;
import com.yueshu.core.util.TreeUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceI extends BaseServiceImpl<SysMenuMapper, SysMenuDO> implements SysMenuService {

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;
    @Autowired
    private SysMenuMapper menuMapper;
    @Autowired
    private SysRoleMapper roleMapper;

    @Override
    public Map<String, Object> getTenantMenuAndHasPerm(Long roleId) {
        SysRoleDO role = roleMapper.selectById(roleId);
        if (SysRoleServiceImpl.PLATFORM_ADMIN.equals(role.getRoleCode()) || SysRoleServiceImpl.TENANT_ADMIN.equals(role.getRoleCode())) {
            throw new BusinessException(500, "管理员的权限不可被修改");
        }
        LambdaQueryWrapper<SysMenuDO> menuWrapper = new LambdaQueryWrapper<>();
        menuWrapper.eq(SysMenuDO::getMenuScope, MenuScope.TENANT);
        // 只有租户菜单 才可以被配置 通用的或者平台管理员菜单不可修改
        List<SysMenuDO> tenantMenu = menuMapper.selectList(menuWrapper);

        List<Long> hasPermMenuId = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDO>()
                        .eq(SysRoleMenuDO::getRoleId, roleId))
                .stream()
                .map(SysRoleMenuDO::getMenuId)
                .toList();

        List<MenuTreeVO> collect = tenantMenu.stream().map(menu -> {
            MenuTreeVO menuTreeVO = new MenuTreeVO();
            BeanUtils.copyProperties(menu, menuTreeVO);
            return menuTreeVO;
        }).collect(Collectors.toList());

        Map<String, Object> map = new HashMap<>();
        map.put("tree", TreeUtils.buildTree(collect, MenuTreeVO::getId, MenuTreeVO::getParentId, MenuTreeVO::getChildren));
        map.put("grantedMenuIds", hasPermMenuId);
        return map;
    }

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public List<MenuTreeVO> getCurrentMenu() {
        //通用菜单 无需权限
        List<SysMenuDO> baseMenus = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>()
                .eq(SysMenuDO::getMenuScope, MenuScope.GLOBAL)
                .ne(SysMenuDO::getMenuType, MenuType.B)
        );

        String roleType;
        if (StpUtil.getRoleList().contains("PLATFORM_ADMIN")) {
            roleType = "PLATFORM_ADMIN";
        } else if (StpUtil.getRoleList().contains("TENANT_ADMIN")) {
            roleType = "TENANT_ADMIN";
        } else {
            roleType = "TENANT_USER";
        }

        switch (roleType) {
            case "PLATFORM_ADMIN":
                List<SysMenuDO> platformAdminMenus = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>()
                        .ne(SysMenuDO::getMenuScope, MenuScope.GLOBAL)
                        .ne(SysMenuDO::getMenuType, MenuType.B));
                baseMenus.addAll(platformAdminMenus);
                break;
            case "TENANT_ADMIN":
                List<SysMenuDO> tenantAdminMenu = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>()
                        .in(SysMenuDO::getMenuScope, Arrays.asList(MenuScope.TENANT_ADMIN, MenuScope.TENANT))
                        .ne(SysMenuDO::getMenuType, MenuType.B)
                );
                baseMenus.addAll(tenantAdminMenu);
                break;
            case "TENANT_USER":
                // 获取所有角色id
                long userId = StpUtil.getLoginIdAsLong();
                List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleDO>()
                                .eq(SysUserRoleDO::getUserId, userId))
                        .stream().map(SysUserRoleDO::getRoleId).toList();
                List<Long> hasMenuIds = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDO>()
                        .in(SysRoleMenuDO::getRoleId, roleIds)
                ).stream().map(SysRoleMenuDO::getMenuId).toList();
                List<SysMenuDO> hasMenu = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>()
                        .eq(SysMenuDO::getMenuScope, MenuScope.TENANT)
                        .ne(SysMenuDO::getMenuType, MenuType.B)
                        .in(SysMenuDO::getId, hasMenuIds)
                );
                baseMenus.addAll(hasMenu);
                break;
            default:
                // 未知角色处理
                throw new RuntimeException("未知角色");
        }
        List<MenuTreeVO> list = baseMenus.stream().map(item -> {
            MenuTreeVO menuTreeVO = new MenuTreeVO();
            BeanUtils.copyProperties(item, menuTreeVO);
            return menuTreeVO;
        }).toList();
        return TreeUtils.buildTree(list, MenuTreeVO::getId, MenuTreeVO::getParentId, MenuTreeVO::getChildren);
    }


    //    @PostConstruct
    @Transactional
    public void addPerms() {
        List<SysMenuDO> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>().eq(SysMenuDO::getMenuType, MenuType.M));
        menus.forEach(m -> {
            String permPrefix = m.getPerms();
            List<String> list = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>().eq(SysMenuDO::getParentId, m.getId()))
                    .stream().map(SysMenuDO::getTitle).toList();
            SysMenuDO viewButton = new SysMenuDO(m.getMenuScope(), "查看", MenuType.B, m.getId(), null, permPrefix + ":view", 1);
            SysMenuDO addButton = new SysMenuDO(m.getMenuScope(), "新增", MenuType.B, m.getId(), null, permPrefix + ":add", 2);
            SysMenuDO editButton = new SysMenuDO(m.getMenuScope(), "编辑", MenuType.B, m.getId(), null, permPrefix + ":edit", 3);
            SysMenuDO deleteButton = new SysMenuDO(m.getMenuScope(), "删除", MenuType.B, m.getId(), null, permPrefix + ":delete", 4);
            SysMenuDO importButton = new SysMenuDO(m.getMenuScope(), "导入", MenuType.B, m.getId(), null, permPrefix + ":import", 5);
            SysMenuDO exportButton = new SysMenuDO(m.getMenuScope(), "导出", MenuType.B, m.getId(), null, permPrefix + ":export", 6);
            SysMenuDO detailButton = new SysMenuDO(m.getMenuScope(), "明细", MenuType.B, m.getId(), null, permPrefix + ":detail", 7);

            List<SysMenuDO> defaultButtons = Arrays.asList(viewButton, addButton, editButton, deleteButton, detailButton, importButton, exportButton);
            List<SysMenuDO> buttons = defaultButtons.stream().filter(i -> !list.contains(i.getTitle())).toList();
            menuMapper.insert(buttons);
        });
        List<Long> menuIds = new SysMenuDO().selectAll().stream().map(SysMenuDO::getId).collect(Collectors.toList());
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuDO>().notIn(SysRoleMenuDO::getMenuId, menuIds));

        List<Long> adminlist = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDO>().eq(SysRoleMenuDO::getRoleId, 1L))
                .stream().map(SysRoleMenuDO::getMenuId).collect(Collectors.toList());

        menuIds.removeAll(adminlist);
        List<SysRoleMenuDO> list = menuIds.stream().map(id -> {
            SysRoleMenuDO sysRoleMenuDO = new SysRoleMenuDO();
            sysRoleMenuDO.setMenuId(id);
            sysRoleMenuDO.setRoleId(1L);
            return sysRoleMenuDO;
        }).toList();

        roleMenuMapper.insert(list);
    }


    @Override
    @Transactional
    public void baseUpdate(Object obj, List<SFunction<SysMenuDO, ?>> uniqueField) {
        SysMenuDTO createDto = (SysMenuDTO) obj;
        Long id = createDto.getId();

        List<Long> childrenIds = menuMapper.selectSelfAndAllChildren(id);
        List<SysMenuDO> sysMenuDOS = menuMapper.selectBatchIds(childrenIds);
        sysMenuDOS.forEach(item -> {
            item.setMenuScope(createDto.getMenuScope());
        });
        menuMapper.updateById(sysMenuDOS);
        super.baseUpdate(obj, uniqueField);
    }

    @Override
    @Transactional
    public void deleteMenu(List<Long> menuIds) {
        List<Long> needDeleteMenuIds = menuIds.stream().flatMap(menuId -> {
            return menuMapper.selectSelfAndAllChildren(menuId).stream();
        }).toList();
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuDO>().in(SysRoleMenuDO::getMenuId, needDeleteMenuIds));
        menuMapper.deleteByIds(needDeleteMenuIds);
    }
}
