package com.yueshu.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.system.annotation.Meta;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_dept")
@Accessors(chain = true)
@Builder
public class SysDeptDO extends BaseDO<SysDeptDO>{
    @TableField("parent_id")
    @Meta(label = "父部门ID")
    private Long parentId = 0L;

    @NotBlank(message = "部门名称不能为空")
    @TableField("dept_name")
    @Meta(label = "部门名称")
    private String deptName;

    @NotBlank(message = "部门编码不能为空")
    @TableField("dept_code")
    @Meta(label = "部门编码")
    private String deptCode;

    @TableField("leader")
    @Meta(label = "负责人")
    private String leader;

    @TableField("phone")
    @Meta(label = "联系电话")
    private String phone;

    @TableField("email")
    @Meta(label = "邮箱")
    private String email;

    @TableField("order_num")
    @Meta(label = "排序号")
    private Integer orderNum = 0;

    @TableField("status")
    @Meta(label = "状态")
    private Integer status = 1;

    @TableField("ancestors")
    @Meta(label = "祖级列表")
    private String ancestors;

    // 创建时规则
    public interface CreateGroup {}
    // 更新时规则
    public interface UpdateGroup {}
}
