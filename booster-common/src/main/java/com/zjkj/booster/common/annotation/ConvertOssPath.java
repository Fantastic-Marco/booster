package com.zjkj.booster.common.annotation;

import java.lang.annotation.*;

/**
 * 支持的类型：
 * <pre>
 * String
 * String[]
 * List<String>、
 * Collection<String>、
 * Set<String>
 * </pre>
 *
 * @author zhongym
 */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ConvertOssPath {

}
