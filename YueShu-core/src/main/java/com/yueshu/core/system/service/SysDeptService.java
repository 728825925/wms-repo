package com.yueshu.core.system.service;

import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.common.Result;
import com.yueshu.system.entity.SysDeptDO;
import com.yueshu.system.vo.DeptTreeVO;

import java.util.List;

/**
 * 部门服务接口
 */
public interface SysDeptService {
    
    /**
     * 获取部门树
     * @return 部门树列表
     */
    List<DeptTreeVO> getDeptTree();
    
    /**
     * 获取所有部门列表
     * @return 部门列表
     */
    List<SysDeptDO> listDepts();
    
    /**
     * 分页查询部门列表
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<SysDeptDO> listDepts(PageQuery<SysDeptDO> query);
    
    /**
     * 新增部门
     * @param deptDO 部门信息
     * @return 操作结果
     */
    Result<Void> addDept(SysDeptDO deptDO);
    
    /**
     * 更新部门
     * @param deptDO 部门信息
     * @return 操作结果
     */
    Result<Void> updateDept(SysDeptDO deptDO);
    
    /**
     * 删除部门
     * @param deptId 部门ID
     * @return 操作结果
     */
    Result<Void> deleteDept(Long deptId);
    
    /**
     * 根据ID获取部门
     * @param deptId 部门ID
     * @return 部门信息
     */
    SysDeptDO getDeptById(Long deptId);
    
    /**
     * 获取子部门
     * @param parentId 父部门ID
     * @return 子部门列表
     */
    List<SysDeptDO> getChildrenDepts(Long parentId);
    
    /**
     * 获取部门下的用户
     * @param deptId 部门ID
     * @return 用户列表
     */
    List<SysDeptDO> getDeptUsers(Long deptId);
    
    /**
     * 检查部门编码是否存在
     * @param deptCode 部门编码
     * @return 是否存在
     */
    boolean checkDeptCodeExists(String deptCode);
    
    /**
     * 更新部门及其子部门的祖先路径
     * @param deptId 部门ID
     */
    void updateDeptAncestors(Long deptId);
}
