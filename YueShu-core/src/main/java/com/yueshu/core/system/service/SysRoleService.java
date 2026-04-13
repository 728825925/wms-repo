package com.yueshu.core.system.service;

import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.domain.dto.SysRoleDTO;
import com.yueshu.core.system.domain.dto.SysRoleUpdateDTO;
import com.yueshu.core.system.domain.entity.SysRoleDO;

import java.util.List;

/**
 * 角色服务接口
 */
public interface SysRoleService {

    /**
     * 获取角色列表
     *
     * @return 角色列表
     */
    List<SysRoleDO> listRoles();

    /**
     * 分页查询角色列表
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<SysRoleDO> listRoles(PageQuery<SysRoleDO> query);

    /**
     * 新增角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    boolean addRole(SysRoleDTO role);

    /**
     * 更新角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    boolean updateRole(SysRoleUpdateDTO role);

    /**
     * 删除角色
     *
     * @param roleIds 角色ID
     * @return 操作结果
     */
    void deleteRole(List<Long> roleIds);

    /**
     * 检查角色编码是否存在
     *
     * @param roleCode 角色编码
     * @return 是否存在
     */
    boolean checkRoleCodeExists(String roleCode);

    /**
     * 分配权限
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void grantPermissions(Long roleId, List<Long> menuIds);
}
