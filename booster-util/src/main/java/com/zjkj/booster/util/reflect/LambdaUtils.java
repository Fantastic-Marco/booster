package com.zjkj.booster.util.reflect;

import cn.hutool.core.util.StrUtil;
import com.zjkj.booster.common.exception.BusinessException;
import com.zjkj.booster.common.function.IGetter;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.lang.invoke.SerializedLambda;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public final class LambdaUtils {
    /**
     * SerializedLambda 反序列化缓存
     */
    private static final Map<Class<?>, SerializedLambda> CLASS_LAMDBA_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, WeakReference<SerializedLambda>> FUNC_CACHE = new ConcurrentHashMap<>();

    /***
     * 转换方法引用为属性名
     * @param fn1 IGetter
     * @return 属性名
     */
    public static <T, S> String getColumn(IGetter<T, ?> fn1, IGetter<S, ?> fn2) {
        String column1 = getColumn(fn1);
        String column2 = getColumn(fn2);
        return StrUtil.join(".", column1, column2);
    }

    /***
     * 转换方法引用为属性名
     * @param fn IGetter
     * @return 属性名
     */
    @SafeVarargs
    public static <T, R> String getColumn(IGetter<T, R>... fn) {
        List<String> columnList = new ArrayList<>();
        for (IGetter<?, ?> iGetter : fn) {
            String column = getColumn(iGetter);
            columnList.add(column);
        }
        return StrUtil.join(".", columnList);
    }

    /***
     * 转换方法引用为属性名
     * @param fn IGetter
     * @return 属性名
     */
    public static <T, R> String getColumn(IGetter<T, R> fn) {
        SerializedLambda lambda = resolve(fn);
        String methodName = lambda.getImplMethodName();
        return methodToProperty(methodName);
    }

    public static String methodToProperty(String methodName) {
        if (methodName.startsWith("is")) {
            return toLowerCaseFirstChar(methodName.substring(2));
        }
        if (!methodName.startsWith("get") && !methodName.startsWith("set")) {
            throw new BusinessException("Error parsing property name '" + methodName + "'.  Didn't start with 'is', 'get' or 'set'.");
        }
        return toLowerCaseFirstChar(methodName.substring(3));
    }

    /**
     * 该缓存可能会在任意不定的时间被清除
     *
     * @param fn  需要解析的 lambda 对象
     * @param <T> 类型，被调用的 Function 对象的目标类型
     * @return 返回解析后的结果
     */
    public static <T, R> SerializedLambda resolve(IGetter<T, R> fn) {
        Class<?> clazz = fn.getClass();
        return Optional.ofNullable(FUNC_CACHE.get(clazz))
                .map(WeakReference::get)
                .orElseGet(() -> {
                    SerializedLambda lambda = null;
                    try {
                        Method method = fn.getClass().getDeclaredMethod("writeReplace");
                        method.setAccessible(Boolean.TRUE);
                        lambda = (SerializedLambda) method.invoke(fn);
                        FUNC_CACHE.put(clazz, new WeakReference<>(lambda));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return lambda;
                });
    }


    public static SerializedLambda getSerializedLambda(Serializable fn) {
        SerializedLambda lambda = CLASS_LAMDBA_CACHE.get(fn.getClass());
        if (lambda == null) {
            try {
                Method method = fn.getClass().getDeclaredMethod("writeReplace");
                method.setAccessible(Boolean.TRUE);
                lambda = (SerializedLambda) method.invoke(fn);
                CLASS_LAMDBA_CACHE.put(fn.getClass(), lambda);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return lambda;
    }

    /**
     * 首字母转换小写
     *
     * @param str 需要转换的字符串
     * @return 转换好的字符串
     */
    public static String toLowerCaseFirstChar(String str) {
        if (StrUtil.isEmpty(str)) {
            return "";
        }
        return str.substring(0, 1).toLowerCase() + str.substring(1);
    }
}
