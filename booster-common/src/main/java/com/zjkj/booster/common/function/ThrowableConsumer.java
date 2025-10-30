package com.zjkj.booster.common.function;

/**
 * {@link java.util.function.Consumer} 的可抛出异常的版本
 *
 * @author itfinally
 */
@FunctionalInterface
public interface ThrowableConsumer<T> {

    /**
     * 对给定的参数执行操作
     *
     * @param arg 外部参数
     * @throws Throwable 未知异常
     */
    void accept(T arg) throws Throwable;
}
