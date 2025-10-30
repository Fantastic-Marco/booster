package com.zjkj.booster.util.reflect;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.zjkj.booster.common.exception.Exceptions;
import org.springframework.aop.framework.AdvisedSupport;
import org.springframework.aop.framework.AopProxy;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Predicate;

/**
 * @author ：qinwexuan
 * @version :1.0
 * @date ：Created in 2021/9/27 下午9:24
 */
public final class ObjectUtils {
    private ObjectUtils() {
        throw new UnsupportedOperationException();
    }

    /**
     * 获取对象实例,包括代理对象
     *
     * @param target 目标对象
     * @return 对象实例
     * @throws Exception
     */
    public static Object getTarget(final Object target) throws Exception {
        if (Objects.isNull(target)) {
            return null;
        }
        if (!AopUtils.isAopProxy(target)) {
            return target;
        }
        final Object singletonTarget = AopProxyUtils.getSingletonTarget(target);
        if (Objects.nonNull(singletonTarget)) {
            return singletonTarget;
        }
        if (AopUtils.isJdkDynamicProxy(target)) {
            return getJdkDynamicProxyTargetObject(target);
        }
        return getCglibProxyTargetObject(target);
    }

    /**
     * 异常栈转字符串
     *
     * @param e 异常
     * @return 异常栈字符串
     */
    public static String getStackTraces(final Exception e) {
        return Exceptions.traceToString(e);
    }

    /**
     * 对象转字符串
     *
     * @param obj 对象
     * @return 字符串|""
     */
    public static String obj2str(final Object obj) {
        if (Objects.isNull(obj)) {
            return "";
        }
        return obj.toString();
    }

    /**
     * 对象转Long
     *
     * @param obj 对象
     * @return Long|0
     */
    public static Long obj2long(final Object obj) {
        final String str = obj2str(obj);
        if (StrUtil.isEmpty(str)) {
            return 0L;
        }
        return Long.valueOf(str);
    }

    /**
     * 对象转时间
     *
     * @param obj 对象
     * @return 时间
     */
    public static LocalDateTime obj2date(final Object obj) {
        if (Objects.isNull(obj)) {
            return null;
        }
        if (obj instanceof LocalDateTime) {
            return (LocalDateTime) obj;
        }
        return LocalDateTimeUtil.parse(obj2str(obj));
    }

    /**
     * 获取ApplicationName
     *
     * @return ApplicationName
     */
    public static String getApplicationName() {
        try {
            final Properties properties = PropertiesLoaderUtils.loadProperties(new EncodedResource(new ClassPathResource("application.yml")));
            return obj2str(properties.get("name"));
        } catch (IOException e) {
            return "";
        }
    }

    /**
     * 判断所有属性是否为空
     *
     * @param t t
     * @return boolean
     */
    public static <T> boolean isAllPropertyNull(T t) {
        if (Objects.isNull(t)) {
            return true;
        }
        return getFields(t).stream().noneMatch(fieldPredicate(t));
    }

    /**
     * 获取字段
     *
     * @param t t
     * @return {@link List <Field>}
     */
    public static <T> List<Field> getFields(T t) {
        final List<Field> fieldList = new ArrayList<>();
        Class<?> aClass = t.getClass();
        while (aClass != null) {
            fieldList.addAll(Arrays.asList(aClass.getDeclaredFields()));
            aClass = aClass.getSuperclass();
        }
        return fieldList;
    }

    /**
     * 字段判断
     *
     * @param t t
     * @return {@link Predicate <Field>}
     */
    private static <T> Predicate<Field> fieldPredicate(T t) {
        return field -> {
            try {
                field.setAccessible(true);
                return Objects.nonNull(field.get(t));
            } catch (IllegalAccessException e) {
                return false;
            }
        };
    }

    private static Object getCglibProxyTargetObject(Object proxy) throws Exception {
        final Field h = proxy.getClass().getDeclaredField("CGLIB$CALLBACK_0");
        h.setAccessible(true);
        final Object dynamicAdvisedInterceptor = h.get(proxy);
        final Field advised = dynamicAdvisedInterceptor.getClass().getDeclaredField("advised");
        advised.setAccessible(true);
        return ((AdvisedSupport) advised.get(dynamicAdvisedInterceptor)).getTargetSource().getTarget();
    }

    private static Object getJdkDynamicProxyTargetObject(Object proxy) throws Exception {
        final Field h = proxy.getClass().getSuperclass().getDeclaredField("h");
        h.setAccessible(true);
        final AopProxy aopProxy = (AopProxy) h.get(proxy);
        final Field advised = aopProxy.getClass().getDeclaredField("advised");
        advised.setAccessible(true);
        return ((AdvisedSupport) advised.get(aopProxy)).getTargetSource().getTarget();
    }
}
