package com.zjkj.booster.common.annotation;

import java.lang.annotation.*;

/**
 * XSS攻击处理
 *
 * @author zhongym
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface XssDefense {

    /**
     * 替换模式
     */
    Pattern pattern() default Pattern.REPLACE;

    /**
     * 替换模式
     **/
    enum Pattern {
        /**
         * 替换模式
         */
        REPLACE,

        /**
         * 转义模式
         */
        ESCAPE
    }

}