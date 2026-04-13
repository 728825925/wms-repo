package com.yueshu.core.system.constant;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public interface BaseEnum {
    String getValue();

    String getLabel();

    abstract String getDictCode();
    abstract String getDictName();
    // 1. 默认方法：返回枚举项描述
    default String text() {
        return getLabel();
    }

    // 2. 默认方法：返回 "value: label" 格式（便于日志/调试）
    default String display() {
        return getValue() + ": " + getLabel();
    }

    // 3. 静态方法：将所有枚举转换为 Map<value, label>（用于前端下拉框）
    static <T extends BaseEnum> Map<String, String> toMap(Class<T> enumType) {
        return Arrays.stream(enumType.getEnumConstants())
                .collect(Collectors.toMap(
                        BaseEnum::getValue,
                        BaseEnum::getLabel,
                        (a, b) -> a,
                        HashMap::new
                ));
    }

    // 4. 静态方法：根据 value 查找枚举实例（通用查找）
    static <T extends BaseEnum> T fromValue(Class<T> enumType, String value) {
        return Arrays.stream(enumType.getEnumConstants())
                .filter(e -> e.getValue().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知的枚举值: " + value));
    }

    // 5. 静态方法：安全查找，返回 Optional
    static <T extends BaseEnum> java.util.Optional<T> of(Class<T> enumType, String value) {
        return Arrays.stream(enumType.getEnumConstants())
                .filter(e -> e.getValue().equals(value))
                .findFirst();
    }

    // 6. 静态方法：获取所有枚举项的列表（用于前端）
    static <T extends BaseEnum> java.util.List<Map<String, String>> list(Class<T> enumType) {
        return Arrays.stream(enumType.getEnumConstants())
                .map(e -> Map.of(
                        "value", e.getValue(),
                        "label", e.getLabel()
                ))
                .collect(Collectors.toList());
    }
}
