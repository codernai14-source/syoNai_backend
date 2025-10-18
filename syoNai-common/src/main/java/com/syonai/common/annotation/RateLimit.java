package com.syonai.common.annotation;

import java.lang.annotation.*;

/**
 * 限流注解
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    /**
     * 限流key前缀
     */
    String prefix() default "rate_limit:";

    /**
     * 限流时间窗口（单位：秒）
     */
    int period() default 60;

    /**
     * 限流时间窗口内的请求次数
     */
    int count() default 100;

    /**
     * 限流类型
     */
    LimitType limitType() default LimitType.DEFAULT;

    /**
     * 提示信息
     */
    String message() default "访问过于频繁，请稍后再试";
}