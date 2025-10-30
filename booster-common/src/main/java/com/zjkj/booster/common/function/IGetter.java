package com.zjkj.booster.common.function;

import java.io.Serializable;
import java.util.function.Function;

/**
 * getter方法接口定义
 */
@FunctionalInterface
public interface IGetter<T,R> extends  Function<T,R>, Serializable {
}
