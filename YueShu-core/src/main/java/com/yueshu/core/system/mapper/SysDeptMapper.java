package com.yueshu.core.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yueshu.core.system.domain.entity.SysDeptDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysDeptMapper extends BaseMapper<SysDeptDO> {


    @Select("SELECT MAX(dept_code) FROM sys_dept " +
            "WHERE parent_id = #{parentCode}")
    String selectMaxChildDeptCode(Long parentId);

    @Select("WITH RECURSIVE dept_tree AS (" +
            "  SELECT * FROM sys_dept WHERE id = #{id} " +
            "  UNION ALL " +
            "  SELECT d.* FROM sys_dept d INNER JOIN dept_tree dt ON d.parent_id = dt.id " +
            ") SELECT * FROM dept_tree")
    List<SysDeptDO> selectAllChildDeptIdsByParentId(Long id);
}
