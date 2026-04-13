package com.yueshu.core.system.service.impl;

import com.yueshu.core.system.domain.base.BaseService;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import com.yueshu.core.system.domain.dto.SysDeptCreateDTO;
import com.yueshu.core.system.domain.dto.TenantCreateDTO;
import com.yueshu.core.system.domain.entity.*;
import com.yueshu.core.system.enumclass.DataScope;
import com.yueshu.core.system.enumclass.UserStatus;
import com.yueshu.core.system.mapper.*;
import com.yueshu.core.system.service.SysMenuService;
import com.yueshu.core.system.service.TenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TenantServiceImpl extends BaseServiceImpl<TenantMapper, TenantDO> implements TenantService {

    @Autowired
    BaseService<SysDeptDO> deptService;
    @Autowired
    private SysMenuService sysMenuService;
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void initTenant(TenantCreateDTO createDTO) {
        TenantDO tenantDO = this.baseSave(createDTO, List.of(TenantDO::getTenantCode));
        tenantDO.setTenantId(tenantDO.getId());
        tenantDO.setMaxUser(5L);
        this.updateById(tenantDO);

        // 创建部门
        SysDeptCreateDTO dept = SysDeptCreateDTO.builder()
                .deptName(createDTO.getName())
                .level(1)
                .seq(1)
                .parentId(null)
                .parentDeptCode(null)
                .build();
        SysDeptDO sysDeptDO = deptService.baseSave(dept, List.of());
        sysDeptDO.setRootId(sysDeptDO.getId());
        sysDeptDO.setDeptId(sysDeptDO.getId());
        sysDeptDO.setTenantId(tenantDO.getId());
        deptService.updateById(sysDeptDO);

        // 创建租户管理员角色
        SysRoleDO admin = new SysRoleDO();
        admin.setRoleCode("TENANT_ADMIN");
        admin.setRoleName("系统管理员");
        admin.setDeptId(sysDeptDO.getId());
        admin.setTenantId(tenantDO.getId());
        admin.setRoleSort(1);
        admin.setDataScope(DataScope.DEPT_ALL);
        roleMapper.insert(admin);
        Long roleId = admin.getId();

        // 创建admin用户
        SysUserDO user = new SysUserDO();
        user.setUsername(createDTO.getContactPhone());
        user.setDeptId(sysDeptDO.getId());
        user.setBindDeptId(sysDeptDO.getId());
        user.setTenantId(tenantDO.getId());
        user.setPassword("123456");
        user.setEmail(createDTO.getContactEmail());
        user.setRealName(createDTO.getContactName());
        user.setPhone(createDTO.getContactPhone());
        user.setNickName(createDTO.getContactName());
        user.setUserStatus(UserStatus.ACTIVE);
        // 加密
        user.encryptPassword();
        userMapper.insert(user);
        Long userId = user.getId();

        // 绑定关系
        SysUserRoleDO userRole = new SysUserRoleDO();
        userRole.setUserId(userId);
        userRole.setRoleId(roleId);
        userRole.setTenantId(tenantDO.getId());
        userRole.setDeptId(sysDeptDO.getId());
        userRoleMapper.insert(userRole);
    }
}
