package com.zjkj.booster.util.reflect;


import com.zjkj.booster.util.collection.Streams;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 该工具可获取声明在类, 属性, 方法, 形参上的所有注解,
 * 包括带有其他注解声明的复合注解.
 *
 * @author itfinally
 */
public final class Annotations {

    private Annotations() {
    }

    /**
     * 获取定义在参数上的注解
     *
     * @param parameter 参数实例
     * @return 注解列表
     */
    public static List<Annotation> getDeclaredAnnotations(Parameter parameter) {
        Objects.requireNonNull(parameter, "参数实例不允许为 null");

        return getAnnotations(parameter.getAnnotations());
    }

    /**
     * 获取定义在方法上的注解
     *
     * @param method 方法实例
     * @return 注解列表
     */
    public static List<Annotation> getDeclaredAnnotations(Method method) {
        Objects.requireNonNull(method, "方法实例不允许为 null");

        return getAnnotations(method.getDeclaredAnnotations());
    }

    /**
     * 获取定义在属性上的注解
     *
     * @param field 属性实例
     * @return 注解列表
     */
    public static List<Annotation> getDeclaredAnnotations(Field field) {
        Objects.requireNonNull(field, "方法实例不允许为 null");

        return getAnnotations(field.getDeclaredAnnotations());
    }

    /**
     * 获取定义在类上的注解
     *
     * @param clazz 类对象
     * @return 注解列表
     */
    public static List<Annotation> getDeclaredAnnotations(Class<?> clazz) {
        Objects.requireNonNull(clazz, "类对象不允许为 null");

        return getAnnotations(clazz.getAnnotations());
    }

    /**
     * 在参数上获取指定的注解
     *
     * @param annotationClass 注解类
     * @param parameter       参数实例
     * @param <T>             注解类型
     * @return Optional
     */
    public static <T extends Annotation> Optional<T> getDeclaredAnnotation(Class<T> annotationClass, Parameter parameter) {
        return getAnnotation(annotationClass, getDeclaredAnnotations(parameter));
    }

    /**
     * 在方法上获取指定的注解
     *
     * @param annotationClass 注解类
     * @param method          方法实例
     * @param <T>             注解类型
     * @return Optional
     */
    public static <T extends Annotation> Optional<T> getDeclaredAnnotation(Class<T> annotationClass, Method method) {
        return getAnnotation(annotationClass, getDeclaredAnnotations(method));
    }

    /**
     * 在属性上获取指定的注解
     *
     * @param annotationClass 注解类
     * @param field           属性实例
     * @param <T>             注解类型
     * @return Optional
     */
    public static <T extends Annotation> Optional<T> getDeclaredAnnotation(Class<T> annotationClass, Field field) {
        return getAnnotation(annotationClass, getDeclaredAnnotations(field));
    }

    /**
     * 在类上获取指定的注解
     *
     * @param annotationClass 注解类
     * @param clazz           参数实例
     * @param <T>             注解类型
     * @return Optional
     */
    public static <T extends Annotation> Optional<T> getDeclaredAnnotation(Class<T> annotationClass, Class<?> clazz) {
        return getAnnotation(annotationClass, getDeclaredAnnotations(clazz));
    }

    private static List<Annotation> getAnnotations(Annotation[] annotations) {
        return Arrays.stream(annotations)

                // core java 的注解都是自包含, 因此需要剔除, 否则会引起死循环
                .filter(annotation -> !annotation.annotationType().getName().startsWith("java.lang.annotation"))
                .flatMap(annotation -> Streams.concat(
                        Stream.of(annotation),
                        getAnnotations(annotation.annotationType().getAnnotations()).stream()
                ))
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private static <T extends Annotation> Optional<T> getAnnotation(
            Class<T> annotationClass, List<Annotation> annotations) {

        return (Optional<T>) Optional.ofNullable(annotations).orElse(new ArrayList<>()).stream()
                .filter(it -> it.annotationType() == annotationClass)
                .findFirst();
    }
}
