package com.zjkj.booster.owl.catcher;


import com.zjkj.booster.owl.datacarrier.ExceptionMessageEvent;

/**
 * 异常捕获器
 *
 * @author qinkangdeid
 * @date 2021/12/11
 */
@FunctionalInterface
public interface ExceptionCatcher {

    /**
     * 事件
     * @param event
     */
    void report(ExceptionMessageEvent event);
}
