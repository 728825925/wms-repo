package com.yueshu.core.log;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yueshu.core.context.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Method;
import java.util.Optional;

@Aspect
@Component
@Slf4j
public class LogAspect {

    @Autowired
    private ObjectMapper objectMapper;

    @Around("@annotation(EfkLog) || execution(* com.yueshu.core..controller.*.*(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        Operation annotation = method.getAnnotation(Operation.class);
        String interfaceName = annotation != null ? annotation.summary() : method.getName();

        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();


        // 设置基础 MDC 字段（这些会被最终日志携带）
        String userId = Optional.ofNullable(UserContext.getCurrentUser())
                .map(UserContext.LoginUser::getUserNameAndRealName)
                .orElse("anonymous");
        MDC.put("userId", userId);
        MDC.put("interface", interfaceName);
        MDC.put("className", className);
        MDC.put("methodName", methodName);

        Object result = null;
        boolean isSuccess = true;
        String errorMsg = null;
        String stackTrace = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable t) {
            isSuccess = false;
            errorMsg = t.getMessage();
            stackTrace = getStackTraceAsString(t);
            throw t;
        } finally {
            long cost = System.currentTimeMillis() - start;
            MDC.put("cost", cost + "ms");
            MDC.put("success", String.valueOf(isSuccess));

            if (isSuccess) {
                // 记录返回值（可选，若不需要可省略）
                String resultStr = result != null ? "有返回" : "无返回";
                MDC.put("result", resultStr);
            } else {
                MDC.put("errorMsg", errorMsg);
                MDC.put("exceptionType", errorMsg != null ? errorMsg.getClass().getSimpleName() : "Unknown");
                if (stackTrace != null) {
                    MDC.put("stack_trace", stackTrace);
                }
            }

            // **只输出一条日志**
            log.info("用户 [{}] 调用了 [{}] 接口", userId, interfaceName);
            MDC.clear();
        }
    }

    // 辅助方法：将堆栈转换为字符串（可选）
    private String getStackTraceAsString(Throwable t) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        t.printStackTrace(pw);
        return sw.toString();
    }
}