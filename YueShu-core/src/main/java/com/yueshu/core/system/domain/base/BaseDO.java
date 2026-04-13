package com.yueshu.core.system.domain.base;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.yueshu.core.system.annotation.Meta;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName(autoResultMap = true)
@ToString
public abstract class BaseDO<T extends Model<T>> extends Model<T> {
    @TableId(type = IdType.AUTO)
    @Meta(label = "id")
    private Long id;

    // 租户ID（多租户核心字段）
    @TableField(value = "tenant_id", fill = FieldFill.INSERT)
    @Meta(label = "租户id")
    private Long tenantId;

    // 部门ID（权限核心字段）
    @TableField(value = "dept_id", fill = FieldFill.INSERT)
    @Meta(label = "数据所属部门id")
    private Long deptId;

    // 审计字段
    @TableField(value = "create_by", fill = FieldFill.INSERT)
    @Meta(label = "创建人", visible = true, isSearchCondition = false, sort = 1000)
    private String createBy;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Meta(label = "创建时间", visible = true, isSearchCondition = false, width = 160, sort = 1000)
    private LocalDateTime createTime;

    @TableField(value = "update_by", fill = FieldFill.INSERT_UPDATE)
    @Meta(label = "修改人", visible = true, sort = 1001)
    private String updateBy;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    @Meta(label = "修改时间", visible = true, width = 160, sort = 1001)
    private LocalDateTime updateTime;
    // 乐观锁
    @Version
    @TableField(value = "version", insertStrategy = FieldStrategy.NOT_NULL)
    @Meta(label = "乐观锁版本")
    private Integer version = 0;

    // 其他业务字段
    @TableField(value = "remark")
    @Meta(label = "备注")
    private String remark;
}
