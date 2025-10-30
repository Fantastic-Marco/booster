package com.zjkj.booster.lock.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 防止重复提交
 *
 * @author zhongym
 */
@Inherited
@Target(ElementType.METHOD)
@Retention(value = RetentionPolicy.RUNTIME)
public @interface NoRepeatSubmit {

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
     * 有效期, 有效期要大于程序执行时间，否则请求还是可能会进来
     *
     * @return expireTime
     */
    int expireTime() default 10;

    /**
     * 时间单位 默认：s
     *
     * @return TimeUnit
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 提示信息，可自定义
     *
     * @return String
     */
    String message() default "重复请求，请稍后重试";

    /**
     * 是否在业务完成后删除key true:删除 false:不删除
     * <p>
     * 当设置为false时，等待有效期后自动删除
     *
     * @return boolean
     */
    boolean delKey() default false;

}
