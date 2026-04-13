package com.yueshu.core.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * @author yuetao
 * 部门管理
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_dept")
@Accessors(chain = true)
@Builder
public class SysDeptDO extends BaseDO<SysDeptDO> {

    @TableField("parent_id")
    @Meta(
            label = "父部门ID",
            visible = true
    )
    private Long parentId = 0L;

    @NotBlank(message = "部门名称不能为空")
    @TableField("dept_name")
    @Meta(
            label = "部门名称",
            visible = true,
            isAddForm = true,
            addRequired = true,
            isEditForm = true,
            editRequired = true
    )
    private String deptName;

    @NotBlank(message = "部门编码不能为空")
    @TableField("dept_code")
    @Meta(
            label = "部门编码",
            visible = true
    )
    private String deptCode;

    @TableField("seq")
    @Meta(
            label = "排序",
            visible = true,
            isAddForm = true,
            addRequired = true,
            isEditForm = true,
            editRequired = true
    )
    private Integer seq;

    @TableField("level")
    @Meta(label = "级别")
    private Integer level;

    @TableField("root_id")
    @Meta(label = "根节点id")
    private Long rootId;
}
