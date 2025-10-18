package com.syonai.common.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁注解
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DistributedLock {
    /**
     * 锁的key前缀
     */
    String prefix() default "distributed_lock:";

    /**
     * 锁的key，支持SpEL表达式
     */
    String key() default "";

    /**
     * 锁的等待时间（单位：秒）
     */
    long waitTime() default 10;

    /**
     * 锁的持有时间（单位：秒）
     */
    long leaseTime() default 60;

    /**
     * 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 锁获取失败时的提示信息
     */
    String message() default "系统繁忙，请稍后再试";
}