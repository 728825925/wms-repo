package com.yueshu.core.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yueshu.system.entity.SysMenuDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenuDO> {

    /**
     * 查出所有一级菜单
     */
    @Select("EXPLAIN ANALYZE\n" +
            "WITH RECURSIVE subordinates AS (\n" +
            "    SELECT \n" +
            "        *,\n" +
            "        CAST(id AS TEXT) AS path_str\n" +
            "    FROM \n" +
            "        sys_menu\n" +
            "    WHERE \n" +
            "        parent_id = 0 AND deleted = 0\n" +
            "\n" +
            "    UNION ALL\n" +
            "\n" +
            "    SELECT \n" +
            "        t.*,\n" +
            "        s.path_str || '->' || CAST(t.id AS TEXT)\n" +
            "    FROM \n" +
            "        sys_menu t\n" +
            "    INNER JOIN \n" +
            "        subordinates s ON t.parent_id = s.id\n" +
            "    WHERE \n" +
            "        t.deleted = 0\n" +
            ")\n" +
            "SELECT * FROM subordinates;")
    List<SysMenuDO> getAllParentIdEquals0();
}
