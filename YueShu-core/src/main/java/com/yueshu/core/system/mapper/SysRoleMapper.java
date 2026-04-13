package com.yueshu.core.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yueshu.core.system.domain.entity.SysRoleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRoleDO> {
    List<String> selectRoleCodesByIds(List<Long> roleIds);

    Long countUsersByRoleId(Long roleId);
}
