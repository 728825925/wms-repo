package com.yueshu.core.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.common.*;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.mapper.SysDeptMapper;
import com.yueshu.core.system.service.SysDeptService;
import com.yueshu.core.system.service.SysUserService;
import com.yueshu.core.util.ListUtils;
import com.yueshu.core.util.PageUtils;
import com.yueshu.core.util.TreeUtils;
import com.yueshu.system.entity.SysDeptDO;
import com.yueshu.system.entity.SysUserDO;
import com.yueshu.system.vo.DeptTreeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门服务实现类
 */
@Service
public class SysDeptServiceImpl implements SysDeptService {
    
    @Autowired
    private SysDeptMapper deptMapper;
    
    @Autowired
    private SysUserService userService;

    @Override
    public List<DeptTreeVO> getDeptTree() {
        List<SysDeptDO> depts = deptMapper.selectList(new LambdaQueryWrapper<SysDeptDO>()
                .orderByAsc(SysDeptDO::getOrderNum));
        
        TreeUtils<DeptTreeVO, Long> treeUtils = new TreeUtils<>(
                DeptTreeVO::getId,
                DeptTreeVO::getParentId,
                TreeUtils.defaultChildrenSetter(DeptTreeVO::getChildren,DeptTreeVO::setChildren),
                DeptTreeVO::getChildren
        );
        
        return treeUtils.buildTree(ListUtils.convertList(depts, DeptTreeVO.class));
    }

    @Override
    public List<SysDeptDO> listDepts() {
        return deptMapper.selectList(new LambdaQueryWrapper<SysDeptDO>()
                .orderByAsc(SysDeptDO::getOrderNum));
    }

    @Override
    public PageResult<SysDeptDO> listDepts(PageQuery<SysDeptDO> query) {
        return PageUtils.buildPage(query, deptMapper::selectPage);
    }

    private DeptTreeVO convertToTreeVO(SysDeptDO dept) {
        return DeptTreeVO.builder()
                .id(dept.getId())
                .parentId(dept.getParentId())
                .name(dept.getDeptName())
                .orderNum(dept.getOrderNum())
                .build();
    }
    
    @Override
    @Transactional
    public Result<Void> addDept(SysDeptDO deptDO) {
        // 检查部门编码是否已存在
        Assert.isTrue(!checkDeptCodeExists(deptDO.getDeptCode()), ResultCode.DEPT_CODE_EXISTS);
        
        // 设置默认值
        if (deptDO.getOrderNum() == null) {
            deptDO.setOrderNum(0);
        }
        if (deptDO.getStatus() == null) {
            deptDO.setStatus(1);
        }
        if (deptDO.getParentId() == null) {
            deptDO.setParentId(0L);
        }
        
        // 设置祖先路径
        if (deptDO.getParentId() != 0L) {
            SysDeptDO parent = deptMapper.selectById(deptDO.getParentId());
            Assert.notNull(parent, ResultCode.PARENT_DEPT_NOT_EXIST);
            deptDO.setAncestors(parent.getAncestors() + "," + parent.getId());
        } else {
            deptDO.setAncestors("0");
        }
        
        Assert.isTrue(deptDO.insert(), ResultCode.DEPT_ADD_FAILED);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> updateDept(SysDeptDO deptDO) {
        SysDeptDO existingDept = deptMapper.selectById(deptDO.getId());
        Assert.notNull(existingDept, ResultCode.DEPT_NOT_EXIST);
        
        // 如果修改了部门编码，需要检查是否重复
        if (!existingDept.getDeptCode().equals(deptDO.getDeptCode())) {
            Assert.isTrue(!checkDeptCodeExists(deptDO.getDeptCode()), ResultCode.DEPT_CODE_EXISTS);
        }
        
        // 检查是否将部门设置为自己的子部门
        Assert.isTrue(!isChildOf(deptDO.getId(), deptDO.getParentId()), ResultCode.DEPT_CIRCULAR_REFERENCE);
        
        // 更新祖先路径
        if (!existingDept.getParentId().equals(deptDO.getParentId())) {
            if (deptDO.getParentId() != 0L) {
                SysDeptDO parent = deptMapper.selectById(deptDO.getParentId());
                Assert.notNull(parent, ResultCode.PARENT_DEPT_NOT_EXIST);
                deptDO.setAncestors(parent.getAncestors() + "," + parent.getId());
            } else {
                deptDO.setAncestors("0");
            }
            
            // 更新子部门的祖先路径
            updateDeptAncestors(deptDO.getId());
        }
        
        Assert.isTrue(deptDO.updateById(), ResultCode.DEPT_UPDATE_FAILED);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> deleteDept(Long deptId) {
        SysDeptDO dept = deptMapper.selectById(deptId);
        Assert.notNull(dept, ResultCode.DEPT_NOT_EXIST);
        
        // 检查是否有子部门
        Long count = deptMapper.selectCount(new LambdaQueryWrapper<SysDeptDO>()
                .eq(SysDeptDO::getParentId, deptId));
        if (count > 0) {
            throw new BusinessException(ResultCode.DEPT_HAS_CHILDREN);
        }
        
        // 检查是否有用户
        List<SysUserDO> users = userService.getUsersByDeptId(deptId);
        if (!users.isEmpty()) {
            throw new BusinessException(ResultCode.DEPT_HAS_USERS);
        }
        
        Assert.isTrue(deptMapper.deleteById(deptId) > 0, ResultCode.DEPT_DELETE_FAILED);
        return Result.success();
    }

    @Override
    public SysDeptDO getDeptById(Long deptId) {
        return deptMapper.selectById(deptId);
    }

    @Override
    public List<SysDeptDO> getChildrenDepts(Long parentId) {
        return deptMapper.selectList(new LambdaQueryWrapper<SysDeptDO>()
                .eq(SysDeptDO::getParentId, parentId)
                .orderByAsc(SysDeptDO::getOrderNum));
    }

    @Override
    public List<SysDeptDO> getDeptUsers(Long deptId) {
        // 这里返回的是用户列表，但方法签名返回的是部门列表，需要修正
        // 暂时返回空列表，实际应该返回用户列表
        return new ArrayList<>();
    }

    @Override
    public boolean checkDeptCodeExists(String deptCode) {
        return deptMapper.selectCount(new LambdaQueryWrapper<SysDeptDO>()
                .eq(SysDeptDO::getDeptCode, deptCode)) > 0;
    }

    @Override
    @Transactional
    public void updateDeptAncestors(Long deptId) {
        SysDeptDO dept = deptMapper.selectById(deptId);
        if (dept == null) {
            return;
        }
        
        // 获取所有子部门
        List<SysDeptDO> children = deptMapper.selectList(new LambdaQueryWrapper<SysDeptDO>()
                .like(SysDeptDO::getAncestors, dept.getAncestors() + "," + deptId));
        
        // 更新子部门的祖先路径
        children.forEach(child -> {
            child.setAncestors(dept.getAncestors() + "," + deptId);
            child.updateById();
        });
    }
    
    /**
     * 检查deptId是否为parentId的子部门
     * @param deptId 部门ID
     * @param parentId 父部门ID
     * @return 是否为子部门
     */
    private boolean isChildOf(Long deptId, Long parentId) {
        if (parentId == null || parentId == 0L) {
            return false;
        }
        
        SysDeptDO parent = deptMapper.selectById(parentId);
        if (parent == null) {
            return false;
        }
        
        // 递归检查
        if (parent.getParentId().equals(deptId)) {
            return true;
        }
        
        return isChildOf(deptId, parent.getParentId());
    }
} 