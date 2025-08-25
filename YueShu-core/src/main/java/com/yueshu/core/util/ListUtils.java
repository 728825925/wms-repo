package com.yueshu.core.util;

import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

public class ListUtils {
    public static <S, T> List<T> convertList(List<S> sourceList, Class<T> targetClass) {
        if (sourceList == null || sourceList.isEmpty()) {
            return new ArrayList<>();
        }

        List<T> targetList = new ArrayList<>();
        for (S source : sourceList) {
            try {
                T target = targetClass.getDeclaredConstructor().newInstance();
                BeanUtils.copyProperties(source, target);  // 修正参数顺序
                targetList.add(target);
            } catch (Exception e) {
                throw new RuntimeException("对象转换失败：" + source.getClass() + " -> " + targetClass, e);
            }
        }
        return targetList;
    }
}