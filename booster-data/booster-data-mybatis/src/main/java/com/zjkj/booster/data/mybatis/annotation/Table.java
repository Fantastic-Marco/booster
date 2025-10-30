package com.zjkj.booster.data.mybatis.annotation;

/**
 * @author zhongym
 */
public @interface Table {
    /**
     * 表名，不设置使用使用配置
     *
     * @return 表名
     */
    String value();

    /**
     * 字段名，不设置默认使用全局配置
     *
     * @return 字段名
     */
    String column() default "";
}
