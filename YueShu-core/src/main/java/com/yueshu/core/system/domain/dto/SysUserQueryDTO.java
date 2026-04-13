package com.yueshu.core.system.domain.dto;

import com.yueshu.core.system.enumclass.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SysUserQueryDTO {
    private List<Long> roleId;

    private Long id;

    private Long deptId;

    private String username;

    private String phone;

    private String email;

    private String realName;

    private Long bindDeptId;

    private String nickName;

    private UserStatus userStatus;

    private String avatar;

    private Long tenantId;

    private String createBy;

    private LocalDateTime createTime;

    private String updateBy;

    private LocalDateTime updateTime;

    private Integer version;

    private String remark;

    private Integer status;
}
