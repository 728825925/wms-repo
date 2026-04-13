package com.yueshu.core.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.common.Assert;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import com.yueshu.core.system.domain.dto.SysRoleDTO;
import com.yueshu.core.system.domain.dto.SysRoleUpdateDTO;
import com.yueshu.core.system.domain.entity.SysMenuDO;
import com.yueshu.core.system.domain.entity.SysRoleDO;
import com.yueshu.core.system.domain.entity.SysRoleMenuDO;
import com.yueshu.core.system.domain.entity.SysUserRoleDO;
import com.yueshu.core.system.enumclass.DataScope;
import com.yueshu.core.system.enumclass.MenuScope;
import com.yueshu.core.system.mapper.SysMenuMapper;
import com.yueshu.core.system.mapper.SysRoleMapper;
import com.yueshu.core.system.mapper.SysRoleMenuMapper;
import com.yueshu.core.system.mapper.SysUserRoleMapper;
import com.yueshu.core.system.service.SysRoleService;
import com.yueshu.core.util.EnumUtils;
import com.yueshu.core.util.PageUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 角色服务实现类
 */
@Service
public class SysRoleServiceImpl extends BaseServiceImpl<SysRoleMapper, SysRoleDO> implements SysRoleService {
    public static final String PLATFORM_ADMIN = "PLATFORM_ADMIN";
    public static final String TENANT_ADMIN = "TENANT_ADMIN";

    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysMenuMapper menuMapper;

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
        if (PLATFORM_ADMIN.equals(role.getRoleCode()) || TENANT_ADMIN.equals(role.getRoleCode())) {
            throw new BusinessException(500, "不合法的角色编码,请重新输入");
        }

        if (!EnumUtils.isValid(DataScope.class, dto.getDataScope())) {
            throw new IllegalArgumentException("非法的数据权限范围: " + dto.getDataScope());
        }
        // 检查角色编码是否已存在
        Assert.isTrue(!checkRoleCodeExists(role.getRoleCode()), ResultCode.ROLE_CODE_EXISTS);

        // 设置默认值
        if (role.getRoleSort() == null) {
            role.setRoleSort(0);
        }
        return role.insert();
    }

    @Override
    @Transactional
    public boolean updateRole(SysRoleUpdateDTO roleDTO) {
        SysRoleDO role = roleMapper.selectById(roleDTO.getId());
        LambdaQueryWrapper<SysRoleDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysRoleDO::getRoleName, roleDTO.getRoleName())
                .ne(SysRoleDO::getId, roleDTO.getId());
        Long codeCount = roleMapper.selectCount(queryWrapper);
        if (codeCount > 0) {
            throw new BusinessException(ResultCode.ROLE_NAME_EXISTS);
        }
        BeanUtils.copyProperties(roleDTO, role);
        roleMapper.updateById(role);
        return true;
    }

    @Override
    @Transactional
    public void deleteRole(List<Long> roleIds) {
        List<SysRoleDO> sysRoleDOList = roleMapper.selectBatchIds(roleIds);
        Assert.state(sysRoleDOList.stream().anyMatch(item -> PLATFORM_ADMIN.equals(item.getRoleCode()) ||
                TENANT_ADMIN.equals(item.getRoleCode())), ResultCode.SUPER_ADMIN_ROLE_PROTECTED);

        Long userCount = userRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRoleDO>().in(SysUserRoleDO::getRoleId, roleIds));
        if (userCount > 0) {
            throw new BusinessException(ResultCode.HAS_RELATIONS);
        }

        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuDO>()
                .in(SysRoleMenuDO::getRoleId, roleIds));

        roleMapper.deleteByIds(roleIds);
    }

    @Override
    public boolean checkRoleCodeExists(String roleCode) {
        return roleMapper.selectCount(new LambdaQueryWrapper<SysRoleDO>()
                .eq(SysRoleDO::getRoleCode, roleCode)) > 0;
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
        LambdaQueryWrapper<SysMenuDO> menuWrapper = new LambdaQueryWrapper<>();
        menuWrapper.in(SysMenuDO::getMenuScope, Arrays.asList(MenuScope.PLATFORM, MenuScope.TENANT_ADMIN, MenuScope.GLOBAL));
        List<Long> platformMenuIdList = menuMapper.selectList(menuWrapper).stream().map(SysMenuDO::getId).toList();
        boolean hasPlatformMenu = menuIds.stream().anyMatch(platformMenuIdList::contains);
        if (hasPlatformMenu) {
            throw new BusinessException(500, "保存失败,数据越权");
        }
        roleMenuMapper.delete(
                new LambdaQueryWrapper<SysRoleMenuDO>().eq(SysRoleMenuDO::getRoleId, roleId)
        );
        List<SysRoleMenuDO> collect = menuIds.stream().map(menuId -> {
            return new SysRoleMenuDO(roleId, menuId);
        }).toList();
        roleMenuMapper.insert(collect);
    }
} 