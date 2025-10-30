package com.zjkj.booster.util.reflect;


import com.zjkj.booster.common.exception.Exceptions;
import com.zjkj.booster.util.tuple.Pair;

import java.lang.reflect.AccessibleObject;
import java.util.Objects;
import java.util.function.Function;



/**
 * @author itfinally
 */
final class Members {
    private Members() {
    }

    static void accessible(AccessibleObject object) {
        if (!object.isAccessible()) {
            object.setAccessible(true);
        }
    }

    /**
     * 迭代类对象的继承链
     *
     * @param clazz      类对象
     * @param defaultVal 找不到指定对象时的默认值
     * @param consumer   消费每次迭代的回调函数, 该函数返回 true 时终止迭代
     * @param <T>        返回的类对象类型
     * @return 返回符合条件的类对象, 或 null
     */
    static <T> T forEachClass(Class<?> clazz, T defaultVal, Function<Class<?>, Pair<Boolean, T>> consumer) {
        for (Class<?> currentClass = clazz;
             Objects.nonNull(currentClass) && clazz != Object.class;
             currentClass = currentClass.getSuperclass()) {

            try {
                Pair<Boolean, T> result = consumer.apply(currentClass);

                Objects.requireNonNull(result, "迭代结果不允许为 null");

                // 如果返回 True 意味着回调函数拿到目标值, 需要立即退出循环并返回值
                if (result.getVal0()) {
                    return result.getVal1();
                }

            } catch (Exception e) {
                throw Exceptions.unchecked(e);
            }
        }

        return defaultVal;
    }
}
