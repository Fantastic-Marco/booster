package com.zjkj.booster.common.function;

/**
 * {@link Runnable} 的可抛出异常的版本
 *
 * @author itfinally
 */
@FunctionalInterface
public interface ThrowableRunnable {

    /**
     * 回调方法
     *
     * @throws Throwable 未知异常
     */
    void run() throws Throwable;
}
