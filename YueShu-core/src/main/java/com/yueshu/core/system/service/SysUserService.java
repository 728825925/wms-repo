package com.yueshu.core.system.service;

import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.domain.dto.SysUserAddDto;
import com.yueshu.core.system.domain.dto.SysUserEditDTO;
import com.yueshu.core.system.domain.dto.SysUserPersonalDataDto;
import com.yueshu.core.system.domain.dto.SysUserQueryDTO;
import com.yueshu.core.system.domain.entity.SysUserDO;
import com.yueshu.core.system.domain.vo.UserInfoVO;

import java.util.List;

/**
 * 用户服务接口
 */
public interface SysUserService {
    
    /**
     * 获取当前用户信息
     * @return 用户信息
     */
    UserInfoVO getUserInfo();

    void updatePersonalData(SysUserPersonalDataDto dto);

    /**
     * 分页查询用户列表
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<SysUserQueryDTO> listUsers(PageQuery<SysUserDO> query);
    
    /**
     * 新增用户
     * @param user 用户信息
     */
    void addUser(SysUserAddDto user);
    
    /**
     * 更新用户
     * @param user 用户信息
     */
    void updateUser(SysUserEditDTO user);
    
    /**
     * 删除用户
     * @param userId 用户ID
     */
    void deleteUser(List<Long> userId);
    
    /**
     * 根据ID获取用户
     * @param userId 用户ID
     * @return 用户信息
     */
    SysUserDO getUserById(Long userId);
    
    /**
     * 分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 重置密码
     * @param userId 用户ID
     */
    void resetPassword(Long userId);
    

    /**
     * 检查用户名是否存在
     * @param account 用户名
     * @return 是否存在
     */
    boolean checkAccountExists(String account);
    
    /**
     * 根据部门ID获取用户列表
     * @param deptId 部门ID
     * @return 用户列表
     */
    Long getUsersByDeptId(Long deptId);
}
