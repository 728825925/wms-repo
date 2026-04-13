package com.yueshu.core.system.annotation;

import java.lang.annotation.*;

/**
 * @author yuetao
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Meta {
    //字段中文名
    String label();

    //字典编码
    String dictCode() default "";

    //对齐方式
    String align() default "left";

    //宽度
    int width() default 150;

    //排序(从小到大)
    int sort() default 999;

    boolean visible() default false;

    boolean isSearchCondition() default false;

    int searchSort() default 999;

    boolean isAddForm() default false;

    boolean addRequired() default false;

    int addSort() default 999;

    boolean isEditForm() default false;

    boolean editRequired() default false;

    int editSort() default 999;

    String regex() default "";

    String validFailMsg() default "校验失败";

    String selectApi() default "";

    String selectLabel() default "";

    String selectValue() default "";

    String type() default "";

}
