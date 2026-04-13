package com.yueshu.core.auth.controller;

import com.yueshu.core.auth.service.impl.AuthServiceImpl;
import com.yueshu.core.common.Result;
import com.yueshu.core.system.service.SysUserService;
import com.yueshu.core.system.domain.dto.LoginDTO;
import com.yueshu.core.system.domain.vo.TokenVO;
import com.yueshu.core.system.domain.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "认证接口", description = "用户登录、登出等相关操作")
public class AuthController {
    @Autowired
    private AuthServiceImpl authServiceImpl;
    @Autowired
    private SysUserService userService;

    @GetMapping("/userinfo")
    @Operation(summary = "获取当前用户信息")
    public Result<UserInfoVO> getCurrentUserInfo() {
        return Result.success(userService.getUserInfo());
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "通过用户名和密码进行登录，成功后返回 token 等信息。")
    public Result<TokenVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.success(authServiceImpl.login(loginDTO));
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出系统，清除当前用户的会话信息。")
    public Result<Void> logout() {
        return authServiceImpl.logout();
    }
}
