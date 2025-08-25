package com.yueshu.core.handler;

import cn.dev33.satoken.stp.StpUtil;
import com.yueshu.core.context.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 排除非Controller方法的请求（如静态资源、404路径）
        if (!(handler instanceof HandlerMethod)) {
            return true; // 放行，由Spring处理404
        }

        // 2. 设置用户信息到ThreadLocal
        String userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsString() : "anonymous";
        UserContext.setCurrentUser(userId);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 3. 必须清理ThreadLocal，否则会导致内存泄漏（尤其线程池场景）
        UserContext.clear();
    }
}
