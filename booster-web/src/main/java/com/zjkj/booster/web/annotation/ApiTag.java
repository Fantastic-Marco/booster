package com.zjkj.booster.web.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

/**
 * API 接口 tag标注注解
 *
 * <pre>
 *  1、给方法标记版本
 *  {@code
 *     @ApiTag(tag = "v0.1")
 *     @PostMapping("/api")
 *  }
 *
 *  2、.easy.api.config 文件加上tag配置
 *  api.tag=@com.zjkj.booster.web.annotation.ApiTag#tag
 *
 *  3、在yapi后台api列表里面，可以通过tag过滤当前版本的接口
 * </pre>
 *
 * @author zhongym
 */
@Target(value = {ElementType.METHOD})
public @interface ApiTag {
    String tag();
}
