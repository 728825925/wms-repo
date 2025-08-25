package com.yueshu.core.util;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringContextUtil implements ApplicationContextAware {
    private static ApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext context) throws BeansException {
        SpringContextUtil.applicationContext = context;
    }

    /**
     * 获取 Spring 容器中的 Bean
     * @param beanName Bean 的名称
     * @param requiredType Bean 的类型
     * @param <T> 泛型
     * @return Bean 实例
     */
    public static <T> T getBean(String beanName, Class<T> requiredType) {
        if (applicationContext == null) {
            throw new IllegalStateException("ApplicationContext is not set");
        }
        return applicationContext.getBean(beanName, requiredType);
    }

    /**
     * 根据类型获取 Bean
     * @param requiredType Bean 的类型
     * @param <T> 泛型
     * @return Bean 实例
     */
    public static <T> T getBean(Class<T> requiredType) {
        if (applicationContext == null) {
            throw new IllegalStateException("ApplicationContext is not set");
        }
        return applicationContext.getBean(requiredType);
    }
}
