package com.yueshu.core.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * @author yuetao
 * 字段配置
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("sys_column_config") // 对应数据库表名
@Accessors(chain = true)
public class SysColumnConfigDO extends BaseDO<SysColumnConfigDO> {

    @NotBlank(message = "表格编码不能为空")
    @Size(max = 64, message = "表编码长度不能超过64个字符")
    @TableField("table_code")
    @Meta(label = "表格编码")
    private String tableCode;

    @NotBlank(message = "类名不能为空")
    @Size(max = 128, message = "类名长度不能超过128个字符")
    @TableField("class_name")
    @Meta(label = "类名")
    private String className;

    @TableField("field")
    @Meta(label = "字段")
    private String field;

    @TableField("dict_code")
    @Meta(label = "字典编码")
    private String dictCode;

    @TableField("select_api")
    @Meta(label = "下拉框值来源api")
    private String selectApi;

    @TableField("select_label")
    @Meta(label = "下拉框值label")
    private String selectLabel;

    @TableField("select_value")
    @Meta(label = "下拉框值value")
    private String selectValue;

    @NotBlank(message = "显示名称不能为空")
    @Size(max = 64, message = "显示名称长度不能超过64个字符")
    @TableField("label")
    @Meta(label = "显示名称")
    private String label;

    @TableField("visible")
    @Meta(label = "是否可见")
    private Boolean visible;

    @TableField("is_search_condition")
    @Meta(label = "是否为搜索条件")
    private Boolean isSearchCondition;

    @TableField("search_sort")
    @Meta(label = "搜索表单排序")
    private Integer searchSort = 999;

    @TableField("is_add_form")
    @Meta(label = "是否出现在新增表单")
    private Boolean isAddForm;

    @TableField("add_required")
    @Meta(label = "新增表单是否必填字段")
    private Boolean addRequired;

    @TableField("add_sort")
    @Meta(label = "新增表单排序")
    private Integer addSort;

    @TableField("is_edit_form")
    @Meta(label = "是否出现在编辑表单")
    private Boolean isEditForm;

    @TableField("edit_required")
    @Meta(label = "编辑表单是否必填字段")
    private Boolean editRequired;

    @TableField("edit_sort")
    @Meta(label = "编辑表单排序")
    private Integer editSort;

    @TableField("regex")
    @Meta(label = "正则表达式")
    private String regex;

    @TableField("valid_fail_msg")
    @Meta(label = "校验失败提示信息")
    private String validFailMsg;

    @TableField("width")
    @Meta(label = "宽度")
    private Integer width;

    @Pattern(regexp = "left|center|right", message = "对齐方式必须为 left/center/right")
    @TableField("align")
    @Meta(label = "对齐方式")
    private String align;

    @TableField("sort")
    @Meta(label = "排序")
    private Integer sort;

    @NotBlank(message = "类型不能为空")
    @Pattern(regexp = "string|number|date|enum|dateRange", message = "列类型只能是 string/number/date/enum/dateRange")
    @TableField("type")
    @Meta(label = "类型")
    private String type;

}
