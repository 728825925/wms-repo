package com.yueshu.core.log;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
public class TraceIdFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        try {
            // 尝试从请求头中获取（如果是上游服务传过来的）
            String traceId = ((HttpServletRequest) request).getHeader("X-Trace-Id");
            if (traceId == null || traceId.isEmpty()) {
                traceId = UUID.randomUUID().toString().replace("-", "");
            }
            MDC.put("traceId", traceId);
            chain.doFilter(request, response);
        } catch (Exception e) {
            // 处理异常
        } finally {
            MDC.clear();
        }
    }
}
