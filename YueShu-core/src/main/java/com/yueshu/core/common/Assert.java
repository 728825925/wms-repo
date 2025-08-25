package com.yueshu.core.common;

import com.yueshu.core.exception.BusinessException;

import java.util.Collection;

public final class Assert {

    // 私有构造防止实例化
    private Assert() {
    }

    public static void state(boolean condition, ResultCode errorCode) {
        if (condition) {
            throw new BusinessException(errorCode);
        }
    }

    public static void isTrue(boolean condition, ResultCode errorCode) {
        if (!condition) {
            throw new BusinessException(errorCode);
        }
    }

    public static void notNull(Object object, ResultCode errorCode) {
        if (object == null) {
            throw new BusinessException(errorCode);
        }
    }

    public static void notBlank(String text, ResultCode errorCode) {
        if (text == null || text.trim().isEmpty()) {
            throw new BusinessException(errorCode);
        }
    }

    public static void equals(Object expected, Object actual, ResultCode errorCode) {
        if (expected == null || !expected.equals(actual)) {
            throw new BusinessException(errorCode);
        }
    }

    public static void notEmpty(Collection<?> collection, ResultCode errorCode) {
        if (collection == null || collection.isEmpty()) {
            throw new BusinessException(errorCode);
        }
    }

    public static void isFalse(boolean condition, ResultCode errorCode) {
        if (condition) {
            throw new BusinessException(errorCode);
        }
    }

}
