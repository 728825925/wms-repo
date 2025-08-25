package com.yueshu.core.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.common.Assert;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.dto.SysRoleDTO;
import com.yueshu.core.system.mapper.SysRoleMapper;
import com.yueshu.core.system.mapper.SysRoleMenuMapper;
import com.yueshu.core.system.mapper.SysUserRoleMapper;
import com.yueshu.core.system.service.SysRoleService;
import com.yueshu.core.util.EnumUtils;
import com.yueshu.core.util.PageUtils;
import com.yueshu.system.entity.SysRoleDO;
import com.yueshu.system.entity.SysRoleMenuDO;
import com.yueshu.system.entity.SysUserRoleDO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Override
    public List<SysRoleDO> listRoles() {
        return roleMapper.selectList(new LambdaQueryWrapper<SysRoleDO>()
                .orderByAsc(SysRoleDO::getRoleSort));
    }

    @Override
    public PageResult<SysRoleDO> listRoles(PageQuery<SysRoleDO> query) {
        return PageUtils.buildPage(query, roleMapper::selectPage);
    }

    @Override
    @Transactional
    public boolean addRole(SysRoleDTO dto) {
        SysRoleDO role = new SysRoleDO();
        BeanUtils.copyProperties(dto, role);
        if (!EnumUtils.isValid(SysRoleDO.DataScope.class, dto.getDataScope())) {
            throw new IllegalArgumentException("非法的数据权限范围: " + dto.getDataScope());
        }
        // 检查角色编码是否已存在
        Assert.isTrue(!checkRoleCodeExists(role.getRoleCode()), ResultCode.ROLE_CODE_EXISTS);

        // 设置默认值
        if (role.getRoleSort() == null) {
            role.setRoleSort(0);
        }
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        if (role.getDataScope() == null) {
            role.setDataScope(SysRoleDO.DataScope.DEPT_AND_CHILD.getValue());
        }
        return role.insert();
    }

    @Override
    @Transactional
    public boolean updateRole(SysRoleDTO roleDTO) {
        SysRoleDO role = roleMapper.selectById(roleDTO.getId());
        BeanUtils.copyProperties(roleDTO, role);

        roleMapper.updateById(role);
        return true;
    }

    @Override
    @Transactional
    public void deleteRole(List<Long> roleIds) {
        List<SysRoleDO> sysRoleDOList = roleMapper.selectBatchIds(roleIds);
        Assert.state(sysRoleDOList.stream().anyMatch(item -> "admin".equals(item.getRoleCode())), ResultCode.SUPER_ADMIN_PROTECTED);

        Long userCount = userRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRoleDO>().in(SysUserRoleDO::getRoleId, roleIds));
        if (userCount > 0) {
            throw new BusinessException(ResultCode.HAS_RELATIONS);
        }

        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuDO>()
                .in(SysRoleMenuDO::getRoleId, roleIds));

        roleMapper.deleteByIds(roleIds);
    }

    @Override
    public SysRoleDO getRoleById(Long roleId) {
        return roleMapper.selectById(roleId);
    }

    @Override
    @Transactional
    public void assignPermissions(Long roleId, List<Long> menuIds) {
        SysRoleDO role = roleMapper.selectById(roleId);
        Assert.notNull(role, ResultCode.ROLE_NOT_EXIST);

        // 删除原有权限
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuDO>()
                .eq(SysRoleMenuDO::getRoleId, roleId));

        // 添加新权限
        menuIds.forEach(menuId -> {
            SysRoleMenuDO roleMenu = new SysRoleMenuDO();
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            roleMenu.insert();
        });
    }

    @Override
    public List<Long> getRoleMenus(Long roleId) {
        return roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenuDO>()
                        .eq(SysRoleMenuDO::getRoleId, roleId))
                .stream()
                .map(SysRoleMenuDO::getMenuId)
                .collect(Collectors.toList());
    }

    @Override
    public boolean checkRoleCodeExists(String roleCode) {
        return roleMapper.selectCount(new LambdaQueryWrapper<SysRoleDO>()
                .eq(SysRoleDO::getRoleCode, roleCode)) > 0;
    }

    @Override
    public List<SysRoleDO> getRolesByUserId(Long userId) {
        // 获取用户角色ID列表
        List<Long> roleIds = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleDO>()
                        .eq(SysUserRoleDO::getUserId, userId))
                .stream()
                .map(SysUserRoleDO::getRoleId)
                .collect(Collectors.toList());

        if (roleIds.isEmpty()) {
            return List.of();
        }

        // 获取角色详情
        return roleMapper.selectBatchIds(roleIds);
    }

    /**
     * 授权
     *
     * @param roleId
     * @param menuIds
     */
    @Override
    @Transactional
    public void grantPermissions(Long roleId, List<Long> menuIds) {
        roleMenuMapper.delete(
                new LambdaQueryWrapper<SysRoleMenuDO>().eq(SysRoleMenuDO::getRoleId, roleId)
        );
        List<SysRoleMenuDO> collect = menuIds.stream().map(menuId -> {
            return new SysRoleMenuDO(roleId, menuId);
        }).toList();
        roleMenuMapper.insert(collect);
    }

    /**
     * 检查是否为超级管理员角色
     *
     * @param roleId 角色ID
     * @return 是否为超级管理员角色
     */
    private boolean isSuperAdminRole(Long roleId) {
        // 这里可以根据实际需求定义超级管理员角色
        // 比如角色编码为 "admin" 的角色
        SysRoleDO role = roleMapper.selectById(roleId);
        return role != null && "admin".equals(role.getRoleCode());
    }
} 