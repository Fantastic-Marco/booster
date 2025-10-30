package com.zjkj.booster.data.mybatis.annotation;

import java.lang.annotation.*;

/**
 * 数据权限注解
 *
 * @author zhongym
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataPermission {
    /**
     * 单独配置需要数据权限的表
     */
    Table[] tables() default {};

    /**
     * 忽略权限注解，默认true:启用数据权限，false:关闭数据权限
     */
    boolean enable() default true;
}
