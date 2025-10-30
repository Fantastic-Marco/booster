package com.zjkj.booster.common.function;

/**
 * {@link java.util.function.Function} 的可抛出异常的版本
 *
 * @author itfinally
 */
@FunctionalInterface
public interface ThrowableFunction<T, R> {

    /**
     * 将此函数应用于给定参数
     *
     * @param arg 外部参数
     * @return 返回指定的值
     * @throws Throwable 未知异常
     */
    R apply(T arg) throws Throwable;
}
