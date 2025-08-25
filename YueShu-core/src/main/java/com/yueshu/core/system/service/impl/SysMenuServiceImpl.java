package com.yueshu.core.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.common.*;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.dto.SysMenuDTO;
import com.yueshu.core.system.mapper.SysMenuMapper;
import com.yueshu.core.system.mapper.SysRoleMenuMapper;
import com.yueshu.core.system.service.SysMenuService;
import com.yueshu.core.util.PageUtils;
import com.yueshu.core.util.TreeUtils;
import com.yueshu.system.entity.SysMenuDO;
import com.yueshu.system.entity.SysRoleMenuDO;
import com.yueshu.system.vo.RouterVO;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务实现类
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper menuMapper;

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Override
    public List<RouterVO> getAllMenuTree(Long roleId) {
        List<Long> menuIds = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDO>()
                        .eq(SysRoleMenuDO::getRoleId, roleId))
                .stream()
                .map(SysRoleMenuDO::getMenuId)
                .toList();
        List<SysMenuDO> sysMenuDOS = menuMapper.selectList(null);
        sysMenuDOS.forEach(menu -> {
            menu.setHasPerm(menuIds.contains(menu.getId()));
            if (menu.getMenuType() == SysMenuDO.MenuType.M){
                menu.setHasPerm(false);
            }
        });
        return menuDOToRouterVO(sysMenuDOS);
    }


    @Override
    public List<RouterVO> getCurrentUserRoute() {
        // 获取用户权限和角色
        List<Long> roleIds = StpUtil.getRoleList().stream().map(Long::parseLong).toList();
        List<Long> menuIds = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDO>()
                        .in(SysRoleMenuDO::getRoleId, roleIds))
                .stream()
                .map(SysRoleMenuDO::getMenuId)
                .toList();
        List<SysMenuDO> collect = menuMapper.selectBatchIds(menuIds)
                .stream()
                .filter(item -> item.getVisible() == 0 && item.getStatus() == 0)
                .collect(Collectors.toList());
        return menuDOToRouterVO(collect);
    }

    @Override
    public List<RouterVO> menuDOToRouterVO(List<SysMenuDO> menus) {
        List<RouterVO> list = menus.stream().map(item -> {
            RouterVO routerVO = new RouterVO();
            RouterVO.Meta meta = new RouterVO.Meta();
            BeanUtils.copyProperties(item, meta);
            BeanUtils.copyProperties(item, routerVO);
            routerVO.setMeta(meta);
            return routerVO;
        }).toList();
        TreeUtils<RouterVO, Long> treeUtils = new TreeUtils<>(
                RouterVO::getId,
                RouterVO::getParentId,
                TreeUtils.defaultChildrenSetter(RouterVO::getChildren, RouterVO::setChildren),
                RouterVO::getChildren
        );
        // 构建树
        return treeUtils.buildTree(list);
    }

    @Override
    public PageResult<RouterVO> listMenus(PageQuery<SysMenuDO> query) {
        List<RouterVO> allMenuTree = menuDOToRouterVO(new SysMenuDO().selectAll());

        Condition condition = new Condition();
        condition.setField("parent_id");
        condition.setValue(0L);
        condition.setOperator(Condition.Operator.EQ);
        query.getConditions().add(condition);

        PageResult<SysMenuDO> page = PageUtils.buildPage(query, menuMapper::selectPage);

        List<SysMenuDO> records = page.getRecords();
        List<RouterVO> routerVOS = menuDOToRouterVO(records);

        TreeUtils<RouterVO, Long> treeUtils = new TreeUtils<>(
                RouterVO::getId,
                RouterVO::getParentId,
                TreeUtils.defaultChildrenSetter(RouterVO::getChildren, RouterVO::setChildren),
                RouterVO::getChildren
        );
        PageResult<RouterVO> routerVOPageResult = new PageResult<>();
        routerVOPageResult.setRecords(treeUtils.setNodeChildrenByTree(routerVOS, allMenuTree));
        routerVOPageResult.setPageNum(page.getPageNum());
        routerVOPageResult.setPageSize(page.getPageSize());
        routerVOPageResult.setTotal(page.getTotal());
        return routerVOPageResult;
    }

    @Override
    @Transactional
    public Result<Boolean> addMenu(SysMenuDO menu) {
        // 检查菜单名称是否已存在
        Assert.isTrue(!checkNameExists(menu.getName()), ResultCode.MENU_CODE_EXISTS);

        // 设置默认值
        if (menu.getOrder() == null) {
            menu.setOrder(0);
        }
        if (menu.getVisible() == null) {
            menu.setVisible(0);
        }
        if (menu.getStatus() == null) {
            menu.setStatus(0);
        }
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        menu.setMenuType(menu.getParentId() == null ? SysMenuDO.MenuType.M : SysMenuDO.MenuType.C);
        return Result.success(menu.insert());
    }

    @Override
    @Transactional
    public Result<Boolean> updateMenu(SysMenuDTO menu) {

        SysMenuDO existingMenu = menuMapper.selectById(menu.getId());
        BeanUtils.copyProperties(menu, existingMenu);

        Assert.notNull(existingMenu, ResultCode.MENU_NOT_EXIST);

        // 如果修改了菜单名称，需要检查是否重复
        if (!existingMenu.getName().equals(menu.getName())) {
            Assert.isTrue(!checkNameExists(menu.getName()), ResultCode.MENU_CODE_EXISTS);
        }

        return Result.success(existingMenu.updateById());
    }

    @Override
    @Transactional
    public Result<Boolean> deleteMenu(Long menuId) {
        SysMenuDO menu = menuMapper.selectById(menuId);
        Assert.notNull(menu, ResultCode.MENU_NOT_EXIST);

        // 检查是否有子菜单
        Long count = menuMapper.selectCount(new LambdaQueryWrapper<SysMenuDO>()
                .eq(SysMenuDO::getParentId, menuId));
        if (count > 0) {
            throw new BusinessException(ResultCode.MENU_HAS_CHILDREN);
        }

        // 删除角色菜单关联
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuDO>()
                .eq(SysRoleMenuDO::getMenuId, menuId));

        return Result.success(menuMapper.deleteById(menuId) > 0);
    }

    @Override
    public SysMenuDO getMenuById(Long menuId) {
        return menuMapper.selectById(menuId);
    }

    @Override
    public List<SysMenuDO> getChildrenMenus(Long parentId) {
        return menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>()
                .eq(SysMenuDO::getParentId, parentId)
                .orderByAsc(SysMenuDO::getOrder));
    }

    @Override
    public boolean checkNameExists(String name) {
        return menuMapper.selectCount(new LambdaQueryWrapper<SysMenuDO>()
                .eq(SysMenuDO::getName, name)) > 0;
    }

    @Override
    public List<String> getMenuPermissions() {
        return menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>()
                        .isNotNull(SysMenuDO::getPerms)
                        .ne(SysMenuDO::getPerms, ""))
                .stream()
                .map(SysMenuDO::getPerms)
                .filter(perm -> perm != null && !perm.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }


    /**
     * 检查menuId是否为parentId的子菜单
     *
     * @param menuId   菜单ID
     * @param parentId 父菜单ID
     * @return 是否为子菜单
     */
    private boolean isChildOf(Long menuId, Long parentId) {
        if (parentId == null || parentId == 0L) {
            return false;
        }

        SysMenuDO parent = menuMapper.selectById(parentId);
        if (parent == null) {
            return false;
        }

        // 递归检查
        if (parent.getParentId().equals(menuId)) {
            return true;
        }

        return isChildOf(menuId, parent.getParentId());
    }

    @PostConstruct
    @Transactional
    public void addPerms() {
        List<SysMenuDO> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>().eq(SysMenuDO::getMenuType, SysMenuDO.MenuType.C));
        menus.forEach(m -> {
            String permPrefix = m.getPerms();
            List<String> list = menuMapper.selectList(new LambdaQueryWrapper<SysMenuDO>().eq(SysMenuDO::getParentId, m.getId()))
                    .stream().map(SysMenuDO::getTitle).toList();

            SysMenuDO listButton = new SysMenuDO(m.getId(), "列表", permPrefix + ":list", SysMenuDO.MenuType.F, ":list", null, permPrefix + ":list", "material-symbols:view-list-sharp", 2, 0, 0);
            SysMenuDO addButton = new SysMenuDO(m.getId(), "新增", permPrefix + ":add", SysMenuDO.MenuType.F, ":add", null, permPrefix + ":add", "ep:plus", 2, 0, 0);
            SysMenuDO editButton = new SysMenuDO(m.getId(), "编辑", permPrefix + ":edit", SysMenuDO.MenuType.F, ":edit", null, permPrefix + ":edit", "ep:edit", 2, 0, 0);
            SysMenuDO deleteButton = new SysMenuDO(m.getId(), "删除", permPrefix + ":delete", SysMenuDO.MenuType.F, ":delete", null, permPrefix + ":delete", "ep:delete", 2, 0, 0);
            SysMenuDO exportButton = new SysMenuDO(m.getId(), "导出", permPrefix + ":export", SysMenuDO.MenuType.F, ":export", null, permPrefix + ":export", "material-symbols:export-notes-outline", 2, 0, 0);
            SysMenuDO settingButton = new SysMenuDO(m.getId(), "字段设置", permPrefix + ":setting", SysMenuDO.MenuType.F, ":setting", null, permPrefix + ":setting", "ep:setting", 2, 0, 0);
            SysMenuDO detailButton = new SysMenuDO(m.getId(), "明细", permPrefix + ":detail", SysMenuDO.MenuType.F, ":detail", null, permPrefix + ":detail", "material-symbols:view-headline-rounded", 2, 0, 0);

            List<SysMenuDO> defaultButtons = Arrays.asList(listButton, addButton, editButton, deleteButton, exportButton, settingButton, detailButton);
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
}
