package com.zjkj.booster.util;

import lombok.experimental.UtilityClass;

import java.util.Optional;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/26 下午4:29
 */
@UtilityClass
public class JVMUtil {
    /**
     * 添加JVM退出回调
     *
     * @param hook 回调
     */
    public void shutdownHook(final Runnable hook) {
        Optional.ofNullable(hook).ifPresent(r -> Runtime.getRuntime().addShutdownHook(new Thread(r)));
    }
}
