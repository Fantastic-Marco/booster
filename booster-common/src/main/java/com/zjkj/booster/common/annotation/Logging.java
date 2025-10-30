package com.zjkj.booster.common.annotation;

import java.lang.annotation.*;

/**
 * 标记需要记录日志
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
public @interface Logging {
}
