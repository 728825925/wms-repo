package com.yueshu.core.util;

import com.yueshu.core.system.constant.BaseEnum;
import com.yueshu.core.system.enumclass.DataScope;
import jakarta.validation.constraints.NotBlank;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EnumUtils {
    /**
     * 判断指定的 value 是否存在于该枚举类型中
     *
     * @param enumClass 枚举类类型，必须实现 BaseEnum
     * @param value     要检查的值
     * @param <T>       枚举类型
     * @return true 如果存在
     */
    public static <T extends Enum<?> & BaseEnum> boolean isValid(Class<DataScope> enumClass, @NotBlank(message = "数据权限不能为空") DataScope value) {
        return Arrays.stream(enumClass.getEnumConstants())
                .anyMatch(e -> {
                    return e.equals(value);
                });
    }

    /**
     * 根据 value 获取对应的枚举实例（可选）
     *
     * @param enumClass 枚举类
     * @param value     值
     * @param <T>       枚举类型
     * @return 枚举实例
     * @throws IllegalArgumentException 如果未找到
     */
    public static <T extends Enum<?> & BaseEnum> T of(Class<T> enumClass, String value) {
        return Arrays.stream(enumClass.getEnumConstants())
                .filter(e -> e.getValue().equals(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "非法的枚举值: " + value + "，枚举类型: " + enumClass.getSimpleName()));
    }

    /**
     * 获取所有 value 值（可用于前端下拉框 options）
     */
    public static <T extends Enum<?> & BaseEnum> List<Map<String, String>> getOptions(Class<T> enumClass) {
        return Arrays.stream(enumClass.getEnumConstants())
                .map(e -> {
                    Map<String, String> map = new HashMap<>();
                    map.put("value", e.getValue());
                    map.put("label", e.getLabel());
                    return map;
                })
                .collect(Collectors.toList());
    }
}
