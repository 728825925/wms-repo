package com.yueshu.core.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.auth.service.AuthService;
import com.yueshu.core.common.Assert;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.service.SysUserService;
import com.yueshu.system.dto.LoginDTO;
import com.yueshu.system.entity.SysUserDO;
import com.yueshu.system.vo.TokenVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.yueshu.core.common.ResultCode.*;

@Service
public class AuthServiceImpl implements AuthService {
    @Autowired
    private SysUserService userService;

    //TODO 登陆后给过滤器链 一直往下执行 例如给出报表推送
    public TokenVO login(LoginDTO loginDTO) {
        // 不再需要注入 Mapper，直接使用 ActiveRecord 模式查询用户
        SysUserDO user = new SysUserDO()
                .selectOne(new LambdaQueryWrapper<SysUserDO>()
                        .eq(SysUserDO::getAccount, loginDTO.getAccount()));

        Assert.notNull(user, USER_NOT_EXIST);
        Assert.isTrue(user.passwordMatched(loginDTO.getPassword()), USER_PASSWORD_ERROR);
        Assert.isTrue(user.getLockFlag() == 0, USER_ACCOUNT_LOCKED);
        // SA-Token登录
        StpUtil.login(user.getId());

        // 设置token有效期
        if (loginDTO.getRememberMe()) {
            // 记住我模式 - 7天有效期
            StpUtil.renewTimeout(60 * 60 * 24 * 7);
        } else {
            // 普通模式 - 2小时有效期
            StpUtil.renewTimeout(60 * 60 * 2);
        }

        return TokenVO.builder()
                .token(StpUtil.getTokenValue())
                .build();
    }

    public Result<Void> logout() {
        StpUtil.logout();
        return Result.success();
    }

}
