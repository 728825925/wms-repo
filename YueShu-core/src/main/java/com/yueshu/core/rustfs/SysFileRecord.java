package com.yueshu.core.rustfs;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * @author yuetao
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Builder
@TableName("sys_file_record")
public class SysFileRecord extends BaseDO<SysFileRecord> {

    @TableField(value = "content_type")
    @Meta(
            label = "MIME类型",
            visible = true,
            isSearchCondition = true
    )
    private String contentType;

    @TableField(value = "file_path")
    @Meta(
            label = "文件路径",
            visible = true
    )
    private String filePath;

    @TableField(value = "file_name")
    @Meta(
            label = "原始文件名",
            visible = true,
            isSearchCondition = true
    )
    private String fileName;

    @TableField(value = "file_size")
    @Meta(
            label = "文件大小(字节)",
            visible = true
    )
    private Long fileSize;

    @TableField(value = "biz_module")
    @Meta(
            label = "业务模块",
            visible = true,
            isSearchCondition = true,
            dictCode = "biz_module"
    )
    private BizModule bizModule;

    @TableField(value = "biz_id")
    @Meta(
            label = "关联业务id",
            visible = true
    )
    private Long bizId;

    @TableField(value = "upload_status")
    @Meta(
            label = "上传状态",
            visible = true,
            isSearchCondition = true
    )
    private Boolean uploadStatus = false;
}
