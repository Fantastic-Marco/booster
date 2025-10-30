package com.zjkj.booster.canal.annotation;

import org.springframework.core.annotation.AliasFor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * canal监听器注解
 */
@Order(1)
@Component
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CanalEventListener {
    /**
     * 数据库名称：database schema
     */
    String schema() default "";
    /**
     * 表名称
     */
    String table() default "";

    /**
     * Component组件bean名称
     */
    @AliasFor(annotation = Component.class)
    String value() default "";

}
