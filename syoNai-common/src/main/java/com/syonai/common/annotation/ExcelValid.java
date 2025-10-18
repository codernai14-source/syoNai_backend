package com.syonai.common.annotation;

import java.lang.annotation.*;

/**
 * Excel校验注解
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ExcelValid {
    /**
     * 是否必填
     */
    boolean required() default false;

    /**
     * 正则表达式
     */
    String regex() default "";

    /**
     * 错误提示信息
     */
    String message() default "";

    /**
     * 最大长度
     */
    int maxLength() default -1;

    /**
     * 最小长度
     */
    int minLength() default -1;

    /**
     * 最大值
     */
    double max() default Double.MAX_VALUE;

    /**
     * 最小值
     */
    double min() default Double.MIN_VALUE;
}