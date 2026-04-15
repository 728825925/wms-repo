package com.yueshu.core.system.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 行政区划（sys_region）实体。
 * 不继承 BaseDO，仅映射业务表字段。
 */
@Data
@TableName("sys_region")
public class SysRegionDO {

    @TableId(value = "code", type = IdType.INPUT)
    private String code;

    @TableField("name")
    private String name;

    @TableField("pcode")
    private String pcode;

    @TableField("sname")
    private String sname;

    @TableField("level")
    private Integer level;

    @TableField("mername")
    private String mername;

    @TableField("pinyin")
    private String pinyin;
}
