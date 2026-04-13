package com.yueshu.core.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yueshu.core.system.domain.entity.SysMenuDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenuDO> {

    /**
     * 查出所有子菜单
     */
    @Select("WITH RECURSIVE cte AS (\n" +
            "    SELECT id, parent_id FROM sys_menu WHERE id = #{parentId}\n" +
            "    UNION ALL\n" +
            "    SELECT m.id, m.parent_id FROM sys_menu m INNER JOIN cte ON m.parent_id = cte.id\n" +
            ")\n" +
            "SELECT id FROM cte")
    List<Long> selectSelfAndAllChildren(@Param("parentId") Long parentId);
}
