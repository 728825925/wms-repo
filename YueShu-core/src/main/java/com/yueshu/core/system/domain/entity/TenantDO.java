package com.yueshu.core.system.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.constant.RegexPatterns;
import com.yueshu.core.system.domain.base.BaseDO;
import com.yueshu.core.system.enumclass.TenantStatus;
import lombok.*;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * @author yuetao
 * 租户管理
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_tenant")
@Accessors(chain = true)
@Builder
public class TenantDO extends BaseDO<TenantDO> {

    /**
     * 租户唯一标识（业务ID，非数据库自增ID）
     * 通常由系统生成，如 TENANT_20260113001
     */
    @TableField("tenant_code")
    @Meta(
            label = "租户编码",
            visible = true,
            width = 180,
            isSearchCondition = true,
            isAddForm = true,
            addRequired = true,
            regex = RegexPatterns.TENANT_CODE,
            validFailMsg = "租户编码格式不正确，应为 TENANT_ 开头加(4-15位)数字"
    )
    private String tenantCode;

    @TableField("max_user")
    @Meta(
            label = "最大用户数量",
            visible = true,
            isEditForm = true,
            editRequired = true
    )
    private Long maxUser;

    /**
     * 租户名称（企业/组织名）
     */
    @TableField("name")
    @Meta(
            label = "租户名称",
            visible = true,
            width = 200,
            isSearchCondition = true,
            isAddForm = true,
            addRequired = true,
            isEditForm = true,
            editRequired = true,
            regex = RegexPatterns.GENERAL_NAME,
            validFailMsg = "租户名称不能包含特殊字符"
    )
    private String name;

    /**
     * 联系人
     */
    @TableField("contact_name")
    @Meta(
            label = "联系人",
            visible = true,
            isAddForm = true,
            addRequired = true,
            isEditForm = true,
            editRequired = true
    )
    private String contactName;


    /**
     * 联系电话
     */
    @TableField("contact_phone")
    @Meta(
            label = "联系电话",
            visible = true,
            isAddForm = true,
            addRequired = true,
            isEditForm = true,
            editRequired = true,
            regex = RegexPatterns.PHONE,
            validFailMsg = RegexPatterns.PHONE_VALID_FAIL_MSG
    )
    private String contactPhone;

    /**
     * 联系邮箱
     */
    @TableField("contact_email")
    @Meta(
            label = "联系邮箱",
            visible = true,
            isAddForm = true,
            isEditForm = true,
            regex = RegexPatterns.EMAIL,
            validFailMsg = "邮箱格式不正确"
    )
    private String contactEmail;

    /**
     * 租户状态：0-正常，1-停用，2-过期，3-试用
     */
    @TableField("tenant_status")
    @Meta(
            label = "租户状态",
            visible = true,
            dictCode = "tenant_status", // 需在字典中定义
            isSearchCondition = true,
            isAddForm = true,
            addRequired = true,
            isEditForm = true,
            editRequired = true
    )
    private TenantStatus tenantStatus;

    /**
     * 到期时间（null 表示永久）
     */
    @TableField("expired_at")
    @Meta(
            label = "到期时间",
            visible = true,
            width = 180,
            isAddForm = true,
            isEditForm = true
    )
    private LocalDateTime expiredAt;

    // ================== 辅助方法（可选） ==================

    /**
     * 是否已过期
     */
    @JsonIgnore
    public boolean isExpired() {
        if (this.expiredAt == null) return false;
        return this.expiredAt.isBefore(LocalDateTime.now());
    }

    /**
     * 是否可用（未停用且未过期）
     */
    @JsonIgnore
    public boolean isActive() {
        return this.tenantStatus != null && this.tenantStatus == TenantStatus.ACTIVE && !isExpired();
    }
}
