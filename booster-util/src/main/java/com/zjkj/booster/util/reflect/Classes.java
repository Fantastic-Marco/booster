package com.zjkj.booster.util.reflect;

import java.util.Optional;

import static java.lang.Thread.currentThread;

/**
 * 类加载相关 API
 *
 * @author itfinally
 */
public final class Classes {
    private Classes() {
    }

    /**
     * 根据对应的类名判断对应的类对象是否存在
     *
     * @param className 类名
     * @return 存在对应的类对象则返回 true, 否则返回 false
     */
    public static Optional<Class<?>> lookup(String className) {
        try {
            Class<?> theClass = Class.forName(className, false, currentThread().getContextClassLoader());
            return Optional.of(theClass);

        } catch (ClassNotFoundException ignore) {
            return Optional.empty();
        }
    }
}
