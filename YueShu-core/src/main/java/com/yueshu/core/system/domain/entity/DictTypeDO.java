package com.yueshu.core.system.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.yueshu.system.annotation.Meta;
import com.yueshu.system.entity.BaseDO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * 字典类型实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
@TableName("sys_dict_type")
public class DictTypeDO extends BaseDO<DictTypeDO> {

    @NotBlank(message = "字典类型编码不能为空")
    @Size(max = 64, message = "字典类型编码不能超过64个字符")
    @TableField(value = "type_code", condition = SqlCondition.LIKE)
    @Meta(label = "字典类型编码")
    private String typeCode;

    @NotBlank(message = "字典类型名称不能为空")
    @Size(max = 128, message = "字典类型名称不能超过128个字符")
    @TableField(value = "type_name", condition = SqlCondition.LIKE)
    @Meta(label = "字典类型名称")
    private String typeName;

    @TableField("status")
    @Meta(label = "状态")
    private Integer status; // 0=启用，1=禁用
} 