package com.zjkj.booster.lock.helper;

import com.zjkj.booster.data.redis.commands.CacheCommands;
import com.zjkj.booster.lock.exception.LockException;
import com.zjkj.booster.lock.exception.RepeatSubmitException;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;

import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 基于Redisson的分布式锁
 * <p>
 * 未实现自动续期功能
 *
 * @author zhongym
 */
@Slf4j
@RequiredArgsConstructor
@SuppressWarnings("unused")
public class LockComponent {
    private final CacheCommands cacheCommands;


    /**
     * 表单提交锁
     * <p>
     * 捕获lock底层的{@link LockException} 如果能捕获到的话，说明索取锁失败。这次请求为表单重复提交
     * <p>
     * 默认参数方法
     * 等待时间默认为0s
     * 锁超时时间默认为10s
     *
     * @param supplier 函数调用
     * @param key      redis key的参数
     * @param <R>      函数调用结果的泛型
     * @return 函数调用结果
     */
    @SneakyThrows
    public <R> R submitLock(String key, Supplier<R> supplier) {
        return submitLock(key, supplier, "操作正在处理,请勿重复点击");
    }
    
    @SneakyThrows
    public <R> R submitLock(String key, Supplier<R> supplier, String message) {
        return submitLock(key, 10, supplier, message);
    }

    @SneakyThrows
    public <R> R submitLock(String key, long expiredTimeSeconds, Supplier<R> supplier, String message) {
        Objects.requireNonNull(key);
        R result;
        try {
            result = lock(key, supplier, 0, expiredTimeSeconds, TimeUnit.SECONDS);
        } catch (LockException exception) {
            log.warn("submitLock message :{} ", exception.getMessage());
            throw new RepeatSubmitException(message);
        }
        return result;
    }

    /**
     * 锁
     * 默认参数方法
     * 等待时间默认为0s
     * 锁超时时间默认为10s
     *
     * @param supplier 函数调用
     * @param key      redis key
     * @param <R>      函数调用结果的泛型
     * @return 函数调用结果
     */
    @SneakyThrows
    public <R> R lock(String key, Supplier<R> supplier) {
        return lock(key, supplier, 0, 10, TimeUnit.SECONDS);
    }

    /**
     * 尝试获得锁执行业务逻辑
     *
     * @param key      锁对应的key
     * @param waitTime 等待获得锁的时间
     * @param timeUnit 等待获得锁的时间的单位
     * @param action   业务逻辑
     */
    @SneakyThrows
    public <T> T lock(String key, long waitTime, TimeUnit timeUnit, Supplier<T> action) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(action);
        RLock lock = cacheCommands.getDistributedMutexLock(key);
        boolean tryLock = lock.tryLock(waitTime, timeUnit);
        if (!tryLock) {
            throw new LockException("获取锁失败");
        }
        String threadName = Thread.currentThread().getName();

        try {
            log.info("线程:{},key: {} 【获取锁成功】", threadName, key);
            return action.get();
        } finally {
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
                log.info("线程:{},key: {} 【释放锁】", threadName, key);
            }
        }
    }

    /**
     * 锁
     *
     * @param key         redis key
     * @param supplier    函数调用
     * @param waitTime    等待锁的最大时间
     * @param expiredTime 锁的过期时间
     * @param timeUnit    时间单位
     * @param <R>         函数调用结果的泛型
     * @return 函数调用结果
     */
    @SneakyThrows
    public <R> R lock(String key, Supplier<R> supplier, long waitTime, long expiredTime, TimeUnit timeUnit) {
        Objects.requireNonNull(supplier);
        Objects.requireNonNull(key);

        RLock lock = cacheCommands.getDistributedMutexLock(key);
        String threadName = Thread.currentThread().getName();

        if (lock.tryLock(waitTime, expiredTime, timeUnit)) {
            try {
                log.info("线程:{},key: {} 【获取锁成功】", threadName, key);
                return supplier.get();
            } finally {
                if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                    lock.unlock();
                    log.info("线程:{},key: {} 【释放锁】", threadName, key);
                }
            }
        }
        log.info("线程:{},key:{} 【获取锁失败】", threadName, key);
        throw new LockException("key: " + key + "【获取锁失败】");
    }

    /**
     * 在锁中执行inLockAction,如果该key对应的锁已经被占用则执行unLockAction
     *
     * @param key          锁对应的key
     * @param inLockAction 锁获取成功执行的动作
     * @param unLockAction 锁获取失败执行的动作
     * @param <T>          返回值类型
     * @return 动作返回的结果
     * @since 0.0.16
     */
    public <T> T doInLock(String key, Supplier<T> inLockAction, Supplier<T> unLockAction) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(inLockAction);
        Objects.requireNonNull(unLockAction);
        RLock lock = cacheCommands.getDistributedMutexLock(key);
        String threadName = Thread.currentThread().getName();

        try {
            boolean locked = lock.tryLock();
            log.info("线程:{},key: {} 【获取锁成功】", threadName, key);
            if (!locked) {
                return unLockAction.get();
            }
            return inLockAction.get();
        } finally {
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                log.info("线程:{},key: {} 【释放锁】", threadName, key);
                lock.unlock();
            }
        }
    }


    /**
     * 在锁中执行action,如果该key对应的锁已经被占用则马上会抛出传入的异常ex
     *
     * @param key    锁对应的key
     * @param ex     如果获取锁失败则抛出该异常
     * @param action 需要执行的动作
     * @param <T>    返回值类型
     * @return 动作返回的结果
     * @since 0.0.16
     */
    public <T> T doInLock(String key, RuntimeException ex, Supplier<T> action) {
        return doInLock(key, action, () -> {
            throw ex;
        });
    }

    /**
     * 在锁中执行action,如果该key对应的锁已经被占用则马上会抛出传入的异常ex
     *
     * @param key    锁对应的key
     * @param ex     如果获取锁失败则抛出该异常
     * @param action 需要执行的动作
     * @since 0.0.16
     */
    public void doInLockWithoutReturnValue(String key, RuntimeException ex, Action action) {
        this.doInLock(key, ex, () -> {
            action.exec();
            return null;
        });
    }

    /**
     * 在锁中执行inLockAction,如果该key对应的锁已经被占用则执行unLockAction
     *
     * @param key          锁对应的key
     * @param inLockAction 锁获取成功执行的动作
     * @param unLockAction 锁获取失败执行的动作
     * @since 0.0.16
     */
    public void doInLockWithoutReturnValue(String key, Action inLockAction, Action unLockAction) {
        this.doInLock(key, () -> {
            inLockAction.exec();
            return null;
        }, () -> {
            unLockAction.exec();
            return null;
        });
    }

    @FunctionalInterface
    public interface Action {
        void exec();
    }
}
