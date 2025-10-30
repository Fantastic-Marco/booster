package com.zjkj.booster.lock.aspect;

import com.zjkj.booster.lock.annotation.NoRepeatSubmit;
import com.zjkj.booster.data.redis.commands.CacheCommands;
import com.zjkj.booster.lock.exception.RepeatSubmitException;
import com.zjkj.booster.lock.resolver.KeyResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * @author zhongym
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class NoRepeatSubmitAspect {
    private final CacheCommands cacheCommands;
    private final KeyResolver keyResolver;

    @Pointcut("@annotation(com.zjkj.booster.lock.annotation.NoRepeatSubmit)")
    public void pointCut() {
    }

    @Around("pointCut()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        // 解释lockKey
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();
        NoRepeatSubmit annotation = method.getAnnotation(NoRepeatSubmit.class);

        List<String> keys = new ArrayList<>();
        keys.add(annotation.key());
        keys.addAll(List.of(annotation.keyParts()));

        String lockKey = keyResolver.resolver(keys, pjp);
        String value = UUID.randomUUID().toString();

        //加锁
        Boolean isLock = cacheCommands.setIfAbsent(lockKey, value, annotation.expireTime(), annotation.timeUnit());
        if (!isLock) {
            log.info("获取锁失败,key:{}", lockKey);
            throw new RepeatSubmitException(annotation.message());
        }
        log.info("获取锁成功,key:{}", lockKey);
        try {
            return pjp.proceed();
        } finally {
            if (annotation.delKey()) {
                log.info("释放锁,key:{}", lockKey);
                cacheCommands.deleteIfEquals(lockKey, value);
            }
        }
    }


}
