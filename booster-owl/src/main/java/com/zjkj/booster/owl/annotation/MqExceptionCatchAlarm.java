package com.zjkj.booster.owl.annotation;

import java.lang.annotation.*;

/**
 * @author sxq
 * @date 2022/7/8 10:16 上午
 */
@Documented
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface MqExceptionCatchAlarm {

    /**
     * 告警间隔时间
     * 告警后相隔n秒后再告警，防止重复告警
     * 单位：秒 (默认60秒)
     */
    long gapTime() default 60L;

    /**
     * 交换机
     */
    String exchange();

    /**
     * 队列
     */
    String queue();

    /**
     * vhost
     */
    String vhost();
}
