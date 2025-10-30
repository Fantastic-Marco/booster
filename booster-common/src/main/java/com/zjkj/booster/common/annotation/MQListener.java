package com.zjkj.booster.common.annotation;

import java.lang.annotation.*;

/**
 * <pre>
 *     1 : MQ消息监听注解,声明该类或者该方法为MQ消息监听
 * </pre>
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface MQListener {

    /**
     * 消息配置编码
     * <pre>
     *     如果为空,则忽略该注解
     * </pre>
     *
     * @return 配置编码
     */
    String configCode();
}