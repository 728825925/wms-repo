package com.yueshu.core.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.common.Assert;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.system.domain.dto.SysUserAddDto;
import com.yueshu.core.system.domain.dto.SysUserEditDTO;
import com.yueshu.core.system.domain.dto.SysUserQueryDTO;
import com.yueshu.core.system.mapper.SysUserMapper;
import com.yueshu.core.system.mapper.SysUserRoleMapper;
import com.yueshu.core.system.service.SysMenuService;
import com.yueshu.core.system.service.SysUserService;
import com.yueshu.core.util.PageUtils;
import com.yueshu.system.dto.SysUserDTO;
import com.yueshu.system.entity.BaseDO;
import com.yueshu.system.entity.SysUserDO;
import com.yueshu.system.entity.SysUserRoleDO;
import com.yueshu.system.vo.UserInfoVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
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

    @Override
    public UserInfoVO getUserInfo() {
        long userId = StpUtil.getLoginIdAsLong();
        SysUserDO user = userMapper.selectById(userId);
        // 获取用户权限和角色
        List<String> permissions = StpUtil.getPermissionList();
        List<Long> roles = StpUtil.getRoleList().stream().map(Long::parseLong).toList();

        SysUserDTO sysUserDTO = new SysUserDTO();
        BeanUtils.copyProperties(user, sysUserDTO);
        return UserInfoVO.builder()
                .token(StpUtil.getTokenValue())
                .userInfo(sysUserDTO)
                .permissions(permissions)
                .roles(roles)
                .build();
    }

    @Override
    public PageResult<SysUserQueryDTO> listUsers(PageQuery<SysUserDO> query) {
        PageResult<SysUserDO> page = PageUtils.buildPage(query, userMapper::selectPage);
        List<SysUserDO> records = page.getRecords();
        List<Long> ids = records.stream().map(BaseDO::getId).toList();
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
        newPage.setPageNum(page.getPageNum());
        newPage.setTotal(page.getTotal());
        newPage.setRecords(collect);
        return newPage;
    }

    @Override
    @Transactional
    public void addUser(SysUserAddDto user) {
        // 检查用户名是否已存在
        Assert.isTrue(!checkAccountExists(user.getAccount()), ResultCode.USER_ACCOUNT_EXISTS);

        // 加密密码
//        user.setPassword(PasswordUtil.encrypt(user.getPassword()));
        SysUserDO userDO = new SysUserDO();
        BeanUtils.copyProperties(user, userDO);
        userDO.setLockFlag(0); // 默认未锁定
        userDO.encryptPassword();
//        user.insert();
        Assert.isTrue(userDO.insert(), ResultCode.USER_ADD_FAILED);
    }

    @Override
    @Transactional
    public void updateUser(SysUserEditDTO user) {
        SysUserDO existingUser = userMapper.selectById(user.getId());
//        Assert.notNull(existingUser, ResultCode.USER_NOT_EXIST);

        BeanUtils.copyProperties(user, existingUser);

        if (!CollectionUtils.isEmpty(user.getRoleId()) && user.getId() != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRoleDO>().eq(SysUserRoleDO::getUserId, user.getId()));
            List<SysUserRoleDO> list = user.getRoleId().stream().map(item -> new SysUserRoleDO(user.getId(), item)).toList();
            userRoleMapper.insert(list);
        }

        existingUser.updateById();
        // 如果修改了用户名，需要检查是否重复
//        if (!existingUser.getAccount().equals(user.getAccount())) {
//            Assert.isTrue(!checkAccountExists(user.getAccount()), ResultCode.USER_ACCOUNT_EXISTS);
//        }

        // 如果修改了密码，需要重新加密
//        if (user.getPassword() != null && !user.getPassword().equals("******")) {
//            user.setPassword(PasswordUtil.encrypt(user.getPassword()));
//        } else {
//            user.setPassword(null); // 不更新密码
//        }

//        Assert.isTrue(user.updateById(), ResultCode.USER_UPDATE_FAILED);
    }

    @Override
    @Transactional
    public void deleteUser(List<Long> userIds) {
        List<SysUserDO> users = userMapper.selectBatchIds(userIds);
        Assert.state(users.stream().anyMatch(item -> "admin".equals(item.getAccount())), ResultCode.SUPER_ADMIN_PROTECTED);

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
    public void toggleLock(Long userId) {
        SysUserDO user = userMapper.selectById(userId);
        Assert.notNull(user, ResultCode.USER_NOT_EXIST);

        // 检查是否为超级管理员
        Assert.isTrue(!isSuperAdmin(userId), ResultCode.SUPER_ADMIN_PROTECTED);

        // 切换锁定状态
        user.setLockFlag(user.getLockFlag() == 0 ? 1 : 0);

        Assert.isTrue(user.updateById(), ResultCode.USER_LOCK_FAILED);
    }

    @Override
    public boolean checkAccountExists(String account) {
        return userMapper.selectCount(new LambdaQueryWrapper<SysUserDO>()
                .eq(SysUserDO::getAccount, account)) > 0;
    }

    @Override
    public List<SysUserDO> getUsersByDeptId(Long deptId) {
        return userMapper.selectList(new LambdaQueryWrapper<SysUserDO>()
                .eq(SysUserDO::getDeptId, deptId)
                .eq(SysUserDO::getLockFlag, 0)); // 只查询未锁定的用户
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
