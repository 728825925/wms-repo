package com.yueshu.core.system.service;

import com.yueshu.core.system.domain.vo.DeptTreeVO;

import java.util.List;

/**
 * 部门服务接口
 */
public interface SysDeptService {
    List<DeptTreeVO> getDeptTree();

    String generateDeptCode(Long parentId, String parentCode);

    void deleteDept(Long deptId);

}
