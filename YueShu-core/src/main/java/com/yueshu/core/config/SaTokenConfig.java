package com.yueshu.core.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handler -> {

            // 放行 Swagger 资源路径（避免被拦截）
            SaRouter.match("/api/**")
                    .notMatch("/swagger-ui/**")
                    .notMatch("/swagger-resources/**")
                    .notMatch("/v3/api-docs/**")
                    .notMatch("/api/swagger-ui/**")
                    .notMatch("/api/swagger-resources/**")
                    .notMatch("/api/v3/api-docs/**")
                    .notMatch("/api/auth/login")
                    .notMatch("/api/auth/logout")
                    .notMatch("/api/error")
                    .notMatch("/favicon.ico")
                    .check(r -> StpUtil.checkLogin());

            // 系统管理权限校验
            SaRouter.match("/api/system/user/**", r -> StpUtil.checkPermission("system:user"));
            SaRouter.match("/api/system/role/**", r -> StpUtil.checkPermission("system:role"));
            SaRouter.match("/api/system/menu/**", r -> StpUtil.checkPermission("system:menu"));
            SaRouter.match("/api/system/dept/**", r -> StpUtil.checkPermission("system:dept"));

            // 具体操作权限校验
            SaRouter.match("/api/system/user/list", r -> StpUtil.checkPermission("system:user:list"));
            SaRouter.match("/api/system/user/add", r -> StpUtil.checkPermission("system:user:add"));
            SaRouter.match("/api/system/user/edit", r -> StpUtil.checkPermission("system:user:edit"));
            SaRouter.match("/api/system/user/delete", r -> StpUtil.checkPermission("system:user:delete"));
            SaRouter.match("/api/system/user/assign", r -> StpUtil.checkPermission("system:user:assign"));
            SaRouter.match("/api/system/user/reset-password", r -> StpUtil.checkPermission("system:user:reset-pwd"));
            SaRouter.match("/api/system/user/lock", r -> StpUtil.checkPermission("system:user:lock"));

            SaRouter.match("/api/system/role/list", r -> StpUtil.checkPermission("system:role:list"));
            SaRouter.match("/api/system/role/add", r -> StpUtil.checkPermission("system:role:add"));
            SaRouter.match("/api/system/role/edit", r -> StpUtil.checkPermission("system:role:edit"));
            SaRouter.match("/api/system/role/delete", r -> StpUtil.checkPermission("system:role:delete"));
            SaRouter.match("/api/system/role/assign", r -> StpUtil.checkPermission("system:role:assign"));

            SaRouter.match("/api/system/menu/list", r -> StpUtil.checkPermission("system:menu:list"));
            SaRouter.match("/api/system/menu/add", r -> StpUtil.checkPermission("system:menu:add"));
            SaRouter.match("/api/system/menu/edit", r -> StpUtil.checkPermission("system:menu:edit"));
            SaRouter.match("/api/system/menu/delete", r -> StpUtil.checkPermission("system:menu:delete"));

            SaRouter.match("/api/system/dept/list", r -> StpUtil.checkPermission("system:dept:list"));
            SaRouter.match("/api/system/dept/add", r -> StpUtil.checkPermission("system:dept:add"));
            SaRouter.match("/api/system/dept/edit", r -> StpUtil.checkPermission("system:dept:edit"));
            SaRouter.match("/api/system/dept/delete", r -> StpUtil.checkPermission("system:dept:delete"));

        })).addPathPatterns("/**");
    }
}