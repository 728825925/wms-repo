package com.yueshu.core.system.service.strategy;

public interface DeptCodeStrategy {
    /**
     * 生成子部门编码
     */
    String generateChildCode(String parentCode, String maxExistingChildCode);

    /**
     * 判断 child 是否是 parent 的后代
     */
    boolean isDescendant(String parentCode, String childCode);

    /**
     * 校验编码是否合法
     */
    boolean isValid(String code);

    /**
     * 获取当前策略标识（用于配置）
     */
    String getStrategyName();
}
