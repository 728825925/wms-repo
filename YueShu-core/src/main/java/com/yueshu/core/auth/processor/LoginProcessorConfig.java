package com.yueshu.core.auth.processor;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.exception.BusinessException;
import com.yueshu.core.system.domain.entity.SysUserRoleDO;
import com.yueshu.core.system.domain.entity.TenantDO;
import com.yueshu.core.system.enumclass.UserStatus;
import com.yueshu.core.system.mapper.SysUserRoleMapper;
import com.yueshu.core.system.mapper.TenantMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class LoginProcessorConfig {
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private TenantMapper tenantMapper;

    @Bean
    @Order(20)
    public LoginPreProcessor userCheckPreProcessor() {
        return user -> {
            if (user.getUserStatus() == UserStatus.SUSPENDED) {
                throw new BusinessException(500, "登录失败,用户已冻结");
            }
        };
    }
    @Bean
    @Order(30)
    public LoginPreProcessor deptCheckPreProcessor() {
        return user -> {
            if (user.getBindDeptId() == null) {
                throw new BusinessException(500, "登录失败,用户未绑定部门");
            }
        };
    }

    @Bean
    @Order(20)
    public LoginPreProcessor rolePreProcessor() {
        return user -> {
            LambdaQueryWrapper<SysUserRoleDO> queryWrapper = new LambdaQueryWrapper<>();
            Long count = userRoleMapper.selectCount(queryWrapper.eq(SysUserRoleDO::getUserId, user.getId()));
            if (count == 0) {
                throw new BusinessException(500, "登录失败,用户未绑定角色");
            }
        };
    }

    @Bean
    @Order(40)
    public LoginPreProcessor checkTenantPreProcessor() {
        return user -> {
            Long tenantId = user.getTenantId();
            if (tenantId == null || tenantId == 0L) {
                return;
            }

            TenantDO tenantDO = tenantMapper.selectById(tenantId);
            // 4. 检查过期
            if (tenantDO.isExpired()) {
                throw new BusinessException(500, "该租户已过期，请续费");
            }
        };
    }

}
