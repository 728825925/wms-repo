package com.yueshu.core.system.service;

import com.yueshu.core.system.domain.vo.MenuTreeVO;

import java.util.List;
import java.util.Map;

/**
 * 菜单服务接口
 */
public interface SysMenuService {
    List<MenuTreeVO> getCurrentMenu();

    Map<String, Object> getTenantMenuAndHasPerm(Long roleId);

    void deleteMenu(List<Long> menuIds);

}