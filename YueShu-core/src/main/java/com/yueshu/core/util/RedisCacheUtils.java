package com.yueshu.core.util;

import com.alibaba.fastjson2.JSON;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class RedisCacheUtils {


    public static <T> Map<String, List<T>> getListByKeys(String prefix, List<String> keys, Function<List<String>, Map<String, List<T>>> dbDataFunction, Class<T> clazz) {
        if (keys.isEmpty()) {
            // 直接返回空Map，避免无意义的Redis查询
            return new HashMap<>();
        }
        RedisTemplate redisTemplate = SpringContextUtil.getBean(RedisTemplate.class);
        List<String> fullKeys = keys.stream().map(item -> prefix + item).toList();
        ValueOperations<String, Object> ops = redisTemplate.opsForValue();
        List<Object> cachedValues = ops.multiGet(fullKeys);

        // 创建一个Map用于存储最终结果
        Map<String, List<T>> resultMap = new HashMap<>();

        // 如果缓存中有值，则填充到结果集中
        if (cachedValues != null) {
            for (int i = 0; i < fullKeys.size(); i++) {
                Object value = cachedValues.get(i);
                if (value != null) {
                    if (value instanceof List<?>) {
//                        List<T> cachedList = (List<T>) value;
                        List<T> cachedList = JSON.parseArray(value.toString(), clazz);
                        resultMap.put(keys.get(i), cachedList);
                    }
                }
            }
        }
        // 未命中缓存,需要从数据库查询的keys集合
        List<String> needQueryKeys = keys.stream()
                .filter(key -> !resultMap.containsKey(key))
                .toList();

        //未命中缓存走db查出来的数据
        if (!needQueryKeys.isEmpty()) {
            Map<String, List<T>> dbDataList = dbDataFunction.apply(needQueryKeys);
            dbDataList.forEach((key, value) -> {
                if (!resultMap.containsKey(key)) {
                    ops.set(prefix + key, value, Duration.ofHours(1)); // 设置缓存过期时间为1小时
                    resultMap.put(key, value);
                }
            });
        }
        return resultMap;
    }
}
