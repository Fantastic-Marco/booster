package com.zjkj.booster.common.annotation.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * 开放api 不需要登陆携带token的接口 不校验登陆态
 *
 * @author zhongym
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RUNTIME)
public @interface OpenApi {
}
