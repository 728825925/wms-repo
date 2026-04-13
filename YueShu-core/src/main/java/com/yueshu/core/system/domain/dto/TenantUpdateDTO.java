package com.yueshu.core.system.domain.dto;

import com.yueshu.core.system.constant.RegexPatterns;
import com.yueshu.core.system.enumclass.TenantStatus;
import jakarta.validation.constraints.*;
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
public class TenantUpdateDTO {
    private Long id;

    @Pattern(regexp = RegexPatterns.TENANT_CODE, message = "租户编码格式不正确")
    private String tenantCode;

    @NotBlank
    private String name;

    @NotBlank
    private String contactName;

    /**
     * 联系电话
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String contactPhone;

    @NotNull
    @Min(value = 1, message = "最大用户数至少为1")
    private Long maxUser;

    /**
     * 联系邮箱
     */
    @Email(message = "邮箱格式不正确")
    private String contactEmail;

    private TenantStatus tenantStatus;

    private LocalDateTime expiredAt;
}
