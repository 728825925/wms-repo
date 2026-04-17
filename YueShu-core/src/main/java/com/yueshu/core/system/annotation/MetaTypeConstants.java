package com.yueshu.core.system.annotation;

/**
 * Meta.type 可选常量（用于前端通用表单渲染）。
 *
 * <p>说明：注解参数需要编译期常量，因此这里使用常量类而非枚举。
 */
public final class MetaTypeConstants {
    private MetaTypeConstants() {
    }

    /** 区域级联（省/市/区） */
    public static final String CASCADER_ADDRESS = "Cascader_Address";
}

