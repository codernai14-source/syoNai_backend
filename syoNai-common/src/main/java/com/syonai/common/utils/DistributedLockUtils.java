package com.syonai.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.util.concurrent.TimeUnit;

/**
 * 分布式锁工具类
 *
 * @author syoNai
 * @since 2024-01-01
 */
@Slf4j
public class DistributedLockUtils {
    private static RedissonClient redissonClient;

    /**
     * 设置Redisson客户端
     */
    public static void setRedissonClient(RedissonClient redissonClient) {
        DistributedLockUtils.redissonClient = redissonClient;
    }

    /**
     * 获取分布式锁
     *
     * @param lockKey 锁的键
     * @return 锁对象
     */
    public static RLock getLock(String lockKey) {
        return redissonClient.getLock(lockKey);
    }

    /**
     * 尝试获取锁（无等待时间）
     *
     * @param lockKey 锁的键
     * @return 是否获取成功
     */
    public static boolean tryLock(String lockKey) {
        RLock lock = getLock(lockKey);
        return lock.tryLock();
    }

    /**
     * 尝试获取锁（带等待时间）
     *
     * @param lockKey 锁的键
     * @param waitTime 等待时间
     * @param timeUnit 时间单位
     * @return 是否获取成功
     */
    public static boolean tryLock(String lockKey, long waitTime, TimeUnit timeUnit) {
        RLock lock = getLock(lockKey);
        try {
            return lock.tryLock(waitTime, timeUnit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取分布式锁异常", e);
            return false;
        }
    }

    /**
     * 尝试获取锁（带等待时间和持有时间）
     *
     * @param lockKey 锁的键
     * @param waitTime 等待时间
     * @param leaseTime 锁持有时间
     * @param timeUnit 时间单位
     * @return 是否获取成功
     */
    public static boolean tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit) {
        RLock lock = getLock(lockKey);
        try {
            return lock.tryLock(waitTime, leaseTime, timeUnit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取分布式锁异常", e);
            return false;
        }
    }

    /**
     * 释放锁
     *
     * @param lockKey 锁的键
     */
    public static void unlock(String lockKey) {
        RLock lock = getLock(lockKey);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    /**
     * 执行带锁的任务
     *
     * @param lockKey 锁的键
     * @param task 任务
     * @param <T> 返回类型
     * @return 任务执行结果
     */
    public static <T> T executeWithLock(String lockKey, java.util.function.Supplier<T> task) {
        RLock lock = getLock(lockKey);
        try {
            lock.lock();
            return task.get();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 执行带锁的任务（带持有时间）
     *
     * @param lockKey 锁的键
     * @param leaseTime 锁持有时间
     * @param timeUnit 时间单位
     * @param task 任务
     * @param <T> 返回类型
     * @return 任务执行结果
     */
    public static <T> T executeWithLock(String lockKey, long leaseTime, TimeUnit timeUnit, java.util.function.Supplier<T> task) {
        RLock lock = getLock(lockKey);
        try {
            lock.lock(leaseTime, timeUnit);
            return task.get();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    /**
     * 尝试执行带锁的任务
     *
     * @param lockKey 锁的键
     * @param waitTime 等待时间
     * @param leaseTime 锁持有时间
     * @param timeUnit 时间单位
     * @param task 任务
     * @param <T> 返回类型
     * @return 任务执行结果，如果获取锁失败则返回null
     */
    public static <T> T tryExecuteWithLock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit, java.util.function.Supplier<T> task) {
        RLock lock = getLock(lockKey);
        try {
            if (lock.tryLock(waitTime, leaseTime, timeUnit)) {
                return task.get();
            } else {
                log.warn("获取分布式锁失败，锁键：{}", lockKey);
                return null;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("获取分布式锁异常", e);
            return null;
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}