package com.zjkj.booster.lock.aspect;

import com.zjkj.booster.lock.annotation.DistributedLock;
import com.zjkj.booster.lock.exception.LockException;
import com.zjkj.booster.lock.resolver.KeyResolver;
import com.zjkj.booster.data.redis.commands.CacheCommands;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;

/**
 * @author zhongym
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class DistributedLockAspect {
    private final CacheCommands cacheCommands;
    private final KeyResolver keyResolver;

    @Pointcut("@annotation(com.zjkj.booster.lock.annotation.DistributedLock)")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        // 解释lockKey
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();
        DistributedLock distributedLock = method.getAnnotation(DistributedLock.class);

        List<String> keys = new ArrayList<>();
        keys.add(distributedLock.key());
        keys.addAll(List.of(distributedLock.keyParts()));

        String lockKey = keyResolver.resolver(keys, pjp);

        //加锁
        RLock lock = cacheCommands.getDistributedMutexLock(lockKey);
        boolean isLock = lock.tryLock(distributedLock.waitTime(), distributedLock.timeUnit());
        if (!isLock) {
            log.info("获取锁失败,key:{}", lockKey);
            throw new LockException(distributedLock.message());
        }
        log.info("获取锁成功,key:{}", lockKey);
        try {
            return pjp.proceed();
        } finally {
            log.info("释放锁,key:{}", lockKey);
            if (lock.isLocked() && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

}
