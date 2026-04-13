package com.yueshu.core.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.common.Assert;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.context.UserContext;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseDO;
import com.yueshu.core.system.domain.dto.*;
import com.yueshu.core.system.domain.entity.SysRoleDO;
import com.yueshu.core.system.domain.entity.SysUserDO;
import com.yueshu.core.system.domain.entity.SysUserRoleDO;
import com.yueshu.core.system.domain.entity.TenantDO;
import com.yueshu.core.system.domain.vo.UserInfoVO;
import com.yueshu.core.system.enumclass.UserStatus;
import com.yueshu.core.system.mapper.SysRoleMapper;
import com.yueshu.core.system.mapper.SysUserMapper;
import com.yueshu.core.system.mapper.SysUserRoleMapper;
import com.yueshu.core.system.mapper.TenantMapper;
import com.yueshu.core.system.service.SysMenuService;
import com.yueshu.core.system.service.SysUserService;
import com.yueshu.core.util.PageUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysMenuService menuService;

    @Autowired
    private TenantMapper tenantMapper;

    @Override
    public UserInfoVO getUserInfo() {
        long userId = StpUtil.getLoginIdAsLong();
        SysUserDO user = userMapper.selectById(userId);
        // 获取用户权限和角色
        List<String> roles = StpUtil.getRoleList();
        List<String> permissions = StpUtil.getPermissionList();

        SysUserDTO sysUserDTO = new SysUserDTO();
        BeanUtils.copyProperties(user, sysUserDTO);

        return UserInfoVO.builder()
                .token(StpUtil.getTokenValue())
                .tenantName(StpUtil.getSession().get("tenantName").toString())
                .userInfo(sysUserDTO)
                .perms(permissions)
                .roles(roles)
                .build();
    }

    @Override
    public PageResult<SysUserQueryDTO> listUsers(PageQuery<SysUserDO> query) {
        PageResult<SysUserDO> page = PageUtils.buildPage(query, userMapper::selectPage);
        List<SysUserDO> records = page.getRecords();
        List<Long> ids = records.stream().map(BaseDO::getId).collect(Collectors.toList());
        if (ids.isEmpty()) {
            PageResult<SysUserQueryDTO> result = new PageResult<>();
            result.setPageSize(page.getPageSize());
            result.setCurrent(page.getCurrent());
            result.setTotal(page.getTotal());
            result.setRecords(Collections.emptyList());
            return result;
        }

        Map<Long, List<Long>> roleIdMapByUserId = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleDO>().in(SysUserRoleDO::getUserId, ids))
                .stream().collect(Collectors.groupingBy(SysUserRoleDO::getUserId,
                        Collectors.mapping(SysUserRoleDO::getRoleId, Collectors.toList())));
        List<SysUserQueryDTO> collect = records.stream().map(item -> {
            SysUserQueryDTO sysUserQueryDTO = new SysUserQueryDTO();
            BeanUtils.copyProperties(item, sysUserQueryDTO);
            sysUserQueryDTO.setRoleId(roleIdMapByUserId.getOrDefault(sysUserQueryDTO.getId(), new ArrayList<>()));
            return sysUserQueryDTO;
        }).collect(Collectors.toList());
        PageResult<SysUserQueryDTO> newPage = new PageResult<>();
        newPage.setPageSize(page.getPageSize());
        newPage.setCurrent(page.getCurrent());
        newPage.setTotal(page.getTotal());
        newPage.setRecords(collect);
        return newPage;
    }

    @Override
    @Transactional
    public void addUser(SysUserAddDto user) {
        Long tenantId = UserContext.getCurrentUser().getTenantId();
        if (tenantId != null) {
            TenantDO tenantDO = tenantMapper.selectById(tenantId);
            Long maxUser = tenantDO.getMaxUser();

            Long userCount = userMapper.selectCount(null);
            if (userCount >= maxUser) {
                throw new BusinessException(ResultCode.USER_MAX_COUNT_LIMIT);
            }
        }

        // 检查用户名是否已存在
        Assert.isTrue(!checkAccountExists(user.getUsername()), ResultCode.USER_ACCOUNT_EXISTS);


        SysUserDO userDO = new SysUserDO();
        BeanUtils.copyProperties(user, userDO);
        userDO.setUserStatus(UserStatus.ACTIVE);
        userDO.encryptPassword();

        Assert.isTrue(userDO.insert(), ResultCode.USER_ADD_FAILED);
    }

    @Override
    @Transactional
    public void updateUser(SysUserEditDTO user) {
        SysUserDO existingUser = userMapper.selectById(user.getId());
        BeanUtils.copyProperties(user, existingUser);
        existingUser.updateById();
    }

    @Autowired
    private SysRoleMapper roleMapper;

    @Override
    @Transactional
    public void deleteUser(List<Long> userIds) {
        List<SysUserRoleDO> sysUserRoleDOS = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRoleDO>().in(SysUserRoleDO::getUserId, userIds));
        if (!CollectionUtils.isEmpty(sysUserRoleDOS)) {
            List<Long> roleIds = sysUserRoleDOS.stream().map(SysUserRoleDO::getRoleId).toList();
            List<SysRoleDO> sysRoleDOS = roleMapper.selectBatchIds(roleIds);
            List<String> roleCode = sysRoleDOS.stream().map(SysRoleDO::getRoleCode).toList();
            if (roleCode.contains("PLATFORM_ADMIN") || roleCode.contains("TENANT_ADMIN")) {
                throw new BusinessException(ResultCode.SUPER_ADMIN_PROTECTED);
            }
        }
        userMapper.deleteByIds(userIds);
        // 删除用户角色关联
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRoleDO>()
                .in(SysUserRoleDO::getUserId, userIds));
    }

    @Override
    public SysUserDO getUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        SysUserDO user = userMapper.selectById(userId);
        Assert.notNull(user, ResultCode.USER_NOT_EXIST);

        // 删除原有角色
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRoleDO>()
                .eq(SysUserRoleDO::getUserId, userId));

        // 添加新角色
        roleIds.forEach(roleId -> {
            SysUserRoleDO userRole = new SysUserRoleDO();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRole.insert();
        });
    }

    @Override
    public void resetPassword(Long userId) {
        SysUserDO user = userMapper.selectById(userId);
        Assert.notNull(user, ResultCode.USER_NOT_EXIST);

        // 重置为默认密码 123456
        String defaultPassword = BCrypt.hashpw("123456");
        user.setPassword(defaultPassword);

        Assert.isTrue(user.updateById(), ResultCode.USER_RESET_PWD_FAILED);
    }

    @Override
    @Transactional
    public void updatePersonalData(SysUserPersonalDataDto dto) {
        long userId = StpUtil.getLoginIdAsLong();
        SysUserDO sysUserDO = userMapper.selectById(userId);
        BeanUtils.copyProperties(dto, sysUserDO);
        sysUserDO.encryptPassword();
        sysUserDO.updateById();
    }

    @Override
    public boolean checkAccountExists(String username) {
        return userMapper.selectCount(new LambdaQueryWrapper<SysUserDO>()
                .eq(SysUserDO::getUsername, username)) > 0;
    }

    @Override
    public Long getUsersByDeptId(Long deptId) {
        return userMapper.selectCount(new LambdaQueryWrapper<SysUserDO>()
                .eq(SysUserDO::getBindDeptId, deptId));
    }

    /**
     * 检查是否为超级管理员
     *
     * @param userId 用户ID
     * @return 是否为超级管理员
     */
    private boolean isSuperAdmin(Long userId) {
        // 这里可以根据实际需求定义超级管理员
        // 比如用户ID为1的用户，或者特定角色的用户
        return userId == 1L;
    }

}
