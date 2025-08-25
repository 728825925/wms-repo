package com.yueshu.core.function;

import java.util.List;
import java.util.function.BiFunction;

@FunctionalInterface
public interface GetRedisListFunction<T, R> {
    List<R> getList(String keyPrefix, List<String> redisKeys, BiFunction<T, String, R> mapperFunction);

}
