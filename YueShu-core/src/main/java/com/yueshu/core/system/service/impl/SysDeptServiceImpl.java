package com.yueshu.core.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.base.BaseServiceImpl;
import com.yueshu.core.system.domain.dto.SysDeptCreateDTO;
import com.yueshu.core.system.domain.entity.SysDeptDO;
import com.yueshu.core.system.domain.vo.DeptTreeVO;
import com.yueshu.core.system.mapper.SysDeptMapper;
import com.yueshu.core.system.service.SysDeptService;
import com.yueshu.core.system.service.SysUserService;
import com.yueshu.core.system.service.factory.DeptCodeStrategyFactory;
import com.yueshu.core.system.service.strategy.DeptCodeStrategy;
import com.yueshu.core.util.TreeUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门服务实现类
 */
@Service
public class SysDeptServiceImpl extends BaseServiceImpl<SysDeptMapper, SysDeptDO> implements SysDeptService {
    @Autowired
    private SysDeptMapper deptMapper;

    @Autowired
    private SysUserService userService;

    @Autowired
    private DeptCodeStrategyFactory strategyFactory;

    @Override
    public String generateDeptCode(Long parentId, String parentCode) {
        DeptCodeStrategy strategy = strategyFactory.getCurrentStrategy();
        String maxExistingChildCode = deptMapper.selectMaxChildDeptCode(parentId);
        String newCode = strategy.generateChildCode(parentCode, maxExistingChildCode);

        if (!strategy.isValid(newCode)) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "生成部门编码失败: " + newCode);
        }
        return newCode;
    }

    @Override
    public List<DeptTreeVO> getDeptTree() {
        LambdaQueryWrapper<SysDeptDO> deptWrapper = new LambdaQueryWrapper<>();
        List<SysDeptDO> deptList = deptMapper.selectList(deptWrapper);
        List<DeptTreeVO> treeList = deptList.stream().map(dept -> {
            DeptTreeVO deptTreeVO = new DeptTreeVO();
            BeanUtils.copyProperties(dept, deptTreeVO);
            return deptTreeVO;
        }).collect(Collectors.toList());
        return TreeUtils.buildTree(treeList, DeptTreeVO::getId, DeptTreeVO::getParentId, DeptTreeVO::getChildren);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysDeptDO baseSave(Object obj, List<SFunction<SysDeptDO, ?>> uniqueField) {
        if (!(obj instanceof SysDeptCreateDTO)) {
            throw new IllegalArgumentException("Expected SysDeptDO, but got: " +
                    (obj == null ? "null" : obj.getClass().getName()));
        }
        SysDeptCreateDTO createDto = (SysDeptCreateDTO) obj;
        String deptCodeBySys = this.generateDeptCode(createDto.getParentId(), createDto.getParentDeptCode());
        createDto.setDeptCode(deptCodeBySys);
        return super.baseSave(obj, uniqueField);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDept(Long deptId) {
        LambdaQueryWrapper<SysDeptDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDeptDO::getParentId, deptId);
        Long childCount = deptMapper.selectCount(wrapper);
        if (childCount > 0) {
            throw new BusinessException(ResultCode.HAS_RELATIONS, "该部门存在子部门,删除失败");
        }
        Long count = userService.getUsersByDeptId(deptId);
        if (count == 0) {
            deptMapper.deleteById(deptId);
        } else {
            throw new BusinessException(ResultCode.HAS_RELATIONS, "该部门存在用户,删除失败");
        }
    }
}