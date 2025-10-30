package com.zjkj.booster.common.function;

/**
 * {@link java.util.function.Supplier} 的可抛出异常的版本
 *
 * @author itfinally
 */
@FunctionalInterface
public interface ThrowableSupplier<T> {

    /**
     * 获取结果
     *
     * @return 结果值
     * @throws Throwable 未知异常
     */
    T get() throws Throwable;
}
