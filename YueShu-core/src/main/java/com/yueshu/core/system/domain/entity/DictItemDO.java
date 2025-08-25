package com.yueshu.core.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.yueshu.system.annotation.Meta;
import com.yueshu.system.entity.BaseDO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * 字典项实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
@TableName("sys_dict_item")
public class DictItemDO extends BaseDO<DictItemDO> {

    @NotNull(message = "字典类型ID不能为空")
    @TableField("type_id")
    @Meta(label = "字典类型ID")
    private Long typeId;

    @NotBlank(message = "字典项编码不能为空")
    @Size(max = 64, message = "字典项编码不能超过64个字符")
    @TableField(value = "item_code", condition = SqlCondition.LIKE)
    @Meta(label = "字典项编码")
    private String itemCode;

    @NotBlank(message = "字典项名称不能为空")
    @Size(max = 128, message = "字典项名称不能超过128个字符")
    @TableField(value = "item_name", condition = SqlCondition.LIKE)
    @Meta(label = "字典项名称")
    private String itemName;

    @NotBlank(message = "字典项值不能为空")
    @Size(max = 128, message = "字典项值不能超过128个字符")
    @TableField("item_value")
    @Meta(label = "字典项值")
    private String itemValue;

    @TableField("sort")
    @Meta(label = "排序")
    private Integer sort;

    @TableField("status")
    @Meta(label = "状态")
    private Integer status; // 0=启用，1=禁用
} 