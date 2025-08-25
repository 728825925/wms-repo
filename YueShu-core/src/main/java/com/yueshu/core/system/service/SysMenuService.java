package com.yueshu.core.system.service;

import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.domain.dto.SysMenuDTO;
import com.yueshu.system.entity.SysMenuDO;
import com.yueshu.system.vo.RouterVO;

import java.util.List;

/**
 * 菜单服务接口
 */
public interface SysMenuService {
    
    /**
     * 获取所有菜单树
     * @return 菜单树列表
     */
    List<RouterVO> getAllMenuTree(Long roleId);
    
    /**
     * 获取当前用户可访问的菜单树
     * @return 菜单树列表
     */
    List<RouterVO> getCurrentUserRoute();


    /**
     * 将菜单列表转换为树形结构 前端要的通用结构
     * @param menus 菜单数据
     * @return 树形菜单列表
     */
    List<RouterVO> menuDOToRouterVO(List<SysMenuDO> menus);
    /**
     * 分页查询菜单列表
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<RouterVO> listMenus(PageQuery<SysMenuDO> query);

    /**
     * 新增菜单
     * @param menu 菜单信息
     * @return 操作结果
     */
    Result<Boolean> addMenu(SysMenuDO menu);

    /**
     * 更新菜单
     * @param menu 菜单信息
     * @return 操作结果
     */
    Result<Boolean> updateMenu(SysMenuDTO menu);

    /**
     * 删除菜单
     * @param menuId 菜单ID
     * @return 操作结果
     */
    Result<Boolean> deleteMenu(Long menuId);
    
    /**
     * 根据ID获取菜单
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    SysMenuDO getMenuById(Long menuId);
    
    /**
     * 获取子菜单
     * @param parentId 父菜单ID
     * @return 子菜单列表
     */
    List<SysMenuDO> getChildrenMenus(Long parentId);
    
    /**
     * 检查菜单名称是否存在
     * @param name 菜单名称
     * @return 是否存在
     */
    boolean checkNameExists(String name);
    
    /**
     * 获取菜单权限列表
     * @return 权限列表
     */
    List<String> getMenuPermissions();
}