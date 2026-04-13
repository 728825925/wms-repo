package com.yueshu.core.system.service.factory;

import com.yueshu.core.system.service.strategy.DeptCodeStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DeptCodeStrategyFactory {
    private final Map<String, DeptCodeStrategy> strategies;

    public DeptCodeStrategyFactory(List<DeptCodeStrategy> strategyList) {
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(DeptCodeStrategy::getStrategyName, Function.identity()));
    }

    // 从配置读取当前策略（如 application.yml）
    @Value("${dept.code.strategy:FIXED_4_DIGIT}")
    private String currentStrategyName;

    public DeptCodeStrategy getCurrentStrategy() {
        DeptCodeStrategy strategy = strategies.get(currentStrategyName);
        if (strategy == null) {
            throw new IllegalStateException("Unsupported dept code strategy: " + currentStrategyName);
        }
        return strategy;
    }
}
