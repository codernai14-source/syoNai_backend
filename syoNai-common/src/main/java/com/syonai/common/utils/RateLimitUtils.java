package com.syonai.common.utils;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateIntervalUnit;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;

import java.util.concurrent.TimeUnit;

/**
 * 限流工具类
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Slf4j
public class RateLimitUtils {
    private static RedissonClient redissonClient;

    /**
     * 设置Redisson客户端
     */
    public static void setRedissonClient(RedissonClient redissonClient) {
        RateLimitUtils.redissonClient = redissonClient;
    }

    /**
     * 初始化限流器
     *
     * @param key 限流器键
     * @param rate 速率
     * @param rateInterval 时间间隔
     * @param rateIntervalUnit 时间间隔单位
     * @return 限流器
     */
    public static RRateLimiter initRateLimiter(String key, long rate, long rateInterval, RateIntervalUnit rateIntervalUnit) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(key);
        rateLimiter.trySetRate(RateType.OVERALL, rate, rateInterval, rateIntervalUnit);
        return rateLimiter;
    }

    /**
     * 尝试获取许可
     *
     * @param key 限流器键
     * @param permits 许可数
     * @return 是否获取成功
     */
    public static boolean tryAcquire(String key, long permits) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(key);
        return rateLimiter.tryAcquire(permits);
    }

    /**
     * 尝试获取许可（带等待时间）
     *
     * @param key 限流器键
     * @param permits 许可数
     * @param timeout 等待时间
     * @param timeUnit 时间单位
     * @return 是否获取成功
     */
    public static boolean tryAcquire(String key, long permits, long timeout, TimeUnit timeUnit) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(key);
        try {
            // 使用不带超时参数的tryAcquire方法
            return rateLimiter.tryAcquire(permits);
        } catch (Exception e) {
            log.error("获取限流许可异常", e);
            return false;
        }
    }

    /**
     * 获取许可（阻塞直到获取成功）
     *
     * @param key 限流器键
     * @param permits 许可数
     */
    public static void acquire(String key, long permits) {
        RRateLimiter rateLimiter = redissonClient.getRateLimiter(key);
        rateLimiter.acquire(permits);
    }

    /**
     * 生成默认限流键
     *
     * @param prefix 前缀
     * @param limitType 限流类型
     * @return 限流键
     */
    public static String generateDefaultKey(String prefix, String limitType) {
        switch (limitType) {
            case "IP":
                return prefix + ":IP:" + StpUtil.getLoginDevice();
            case "USER":
                return prefix + ":USER:" + StpUtil.getLoginId();
            default:
                return prefix + ":DEFAULT";
        }
    }

    /**
     * 检查是否超过限流
     *
     * @param prefix 前缀
     * @param limitType 限流类型
     * @param rate 速率
     * @param rateInterval 时间间隔
     * @param rateIntervalUnit 时间间隔单位
     * @param permits 许可数
     * @return 是否超过限流
     */
    public static boolean isRateLimited(String prefix, String limitType, long rate, long rateInterval, 
                                       RateIntervalUnit rateIntervalUnit, long permits) {
        String key = generateDefaultKey(prefix, limitType);
        RRateLimiter rateLimiter = initRateLimiter(key, rate, rateInterval, rateIntervalUnit);
        return !tryAcquire(key, permits);
    }

    /**
     * 检查是否超过限流（带等待时间）
     *
     * @param prefix 前缀
     * @param limitType 限流类型
     * @param rate 速率
     * @param rateInterval 时间间隔
     * @param rateIntervalUnit 时间间隔单位
     * @param permits 许可数
     * @param timeout 等待时间
     * @param timeUnit 时间单位
     * @return 是否超过限流
     */
    public static boolean isRateLimited(String prefix, String limitType, long rate, long rateInterval, 
                                       RateIntervalUnit rateIntervalUnit, long permits, long timeout, TimeUnit timeUnit) {
        String key = generateDefaultKey(prefix, limitType);
        RRateLimiter rateLimiter = initRateLimiter(key, rate, rateInterval, rateIntervalUnit);
        return !tryAcquire(key, permits, timeout, timeUnit);
    }

    /**
     * 删除限流器
     *
     * @param key 限流器键
     */
    public static void deleteRateLimiter(String key) {
        redissonClient.getRateLimiter(key).delete();
    }
}