package com.zjkj.booster.lock.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;


/**
 * @author zhongym
 */
@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface DistributedLock {

    /**
     * key前缀
     */
    String key();

    /**
     * key需要拼接的参数。SpEL表达式。如:
     * <pre>
     * 拼接参数：#order,  #order.name
     * 拼接多个参数： #order.userId
     * 拼接当前登录用户信息，#currentUserId
     * 拼接租户id，#tenantId
     * </pre>
     */
    String[] keyParts() default {};

    /**
     * 等待锁定的最长时间
     */
    int waitTime() default 10;

    /**
     * 时间单位 默认：s
     *
     * @return TimeUnit
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 锁失败的信息
     */
    String message() default "您的操作过于频繁，请稍后再试";


}
