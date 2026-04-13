package com.yueshu.core.system.domain.dto;

import com.yueshu.core.system.enumclass.TenantStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author yuetao
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TenantCreateDTO {

    @NotBlank(message = "code不能为空")
    @Size(min = 6, max = 20, message = "code必须在6-20个字符之间")
    private String tenantCode;

    /**
     * 租户名称（企业/组织名）
     */
    @NotBlank(message = "名称不能为空")
    private String name;

    /**
     * 联系人
     */
    private String contactName;

    /**
     * 联系电话
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String contactPhone;

    @Email(message = "邮箱格式不正确")
    private String contactEmail;

    private LocalDateTime expiredAt;

    private TenantStatus tenantStatus;
}
