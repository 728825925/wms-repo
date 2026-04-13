package com.yueshu.core.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.auth.processor.AfterLoginEventChain;
import com.yueshu.core.auth.processor.LoginPreProcessorChain;
import com.yueshu.core.auth.service.AuthService;
import com.yueshu.core.common.Assert;
import com.yueshu.core.common.Result;
import com.yueshu.core.common.ResultCode;
import com.yueshu.core.system.domain.dto.LoginDTO;
import com.yueshu.core.system.domain.entity.SysUserDO;
import com.yueshu.core.system.domain.vo.TokenVO;
import com.yueshu.core.system.mapper.SysRoleMapper;
import com.yueshu.core.system.mapper.SysUserRoleMapper;
import com.yueshu.core.system.mapper.TenantMapper;
import com.yueshu.core.system.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    private SysUserService userService;
    @Autowired
    private LoginPreProcessorChain loginPreProcessorChain;
    @Autowired
    private AfterLoginEventChain afterLoginEventChain;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private TenantMapper tenantMapper;


    //TODO 登陆后给过滤器链 一直往下执行 例如给出报表推送
    public TokenVO login(LoginDTO loginDTO) {
        SysUserDO user = new SysUserDO()
                .selectOne(new LambdaQueryWrapper<SysUserDO>()
                        .eq(SysUserDO::getUsername, loginDTO.getUsername()));

        Assert.notNull(user, ResultCode.USER_NOT_EXIST);
        Assert.isTrue(user.passwordMatched(loginDTO.getPassword()), ResultCode.USER_PASSWORD_ERROR);

        // 触发责任链校验登录
        loginPreProcessorChain.execute(user);
        // SA-Token登录
        StpUtil.login(user.getId());
        afterLoginEventChain.execute(user);


        return TokenVO.builder()
                .token(StpUtil.getTokenValue())
                .build();
    }

    public Result<Void> logout() {
        StpUtil.logout();
        return Result.success();
    }
}
