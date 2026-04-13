package com.yueshu.core.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import com.yueshu.core.context.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. 排除非Controller方法的请求（如静态资源、404路径）
        if (!(handler instanceof HandlerMethod)) {
            // 放行，由Spring处理404
            return true;
        }
        // 2. 设置用户信息到ThreadLocal
        UserContext.LoginUser loginUser = StpUtil.isLogin() ? (UserContext.LoginUser) StpUtil.getSession().get("loginUser") : null;
        UserContext.setCurrentUser(loginUser);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 3. 必须清理ThreadLocal，否则会导致内存泄漏（尤其线程池场景）
        UserContext.clear();
    }
}
