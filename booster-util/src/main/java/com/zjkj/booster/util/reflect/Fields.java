package com.zjkj.booster.util.reflect;


import com.zjkj.booster.common.exception.Exceptions;
import com.zjkj.booster.util.collection.Lists;
import com.zjkj.booster.util.tuple.Pair;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 对属性对象进行元编程的工具
 * <p>
 * 如果不熟悉元编程概念, 请谨慎使用该工具.
 * <p>
 * 此外, 出于性能的考虑, 尽可能使用 {@link cn.yibuyun.framework.bean.Beans} 代替本工具.
 *
 * @author itfinally
 */
public final class Fields {

    private Fields() {
    }

    /**
     * 根据属性名从指定的类对象获取指定的属性
     *
     * @param fieldName 属性名
     * @param clazz     类对象
     * @return 指定的属性对象
     */
    public static Optional<Field> getDeclaredField(String fieldName, Class<?> clazz) {
        Objects.requireNonNull(fieldName, "属性名称不允许为 null");
        Objects.requireNonNull(clazz, "类对象不允许为 null");

        return Members.forEachClass(clazz, Optional.empty(), currentClass -> {
            // 当存在属性继承的情况时, 子类应当覆盖父类属性
            try {
                return new Pair<>(true, Optional.of(currentClass.getDeclaredField(fieldName)));

            } catch (NoSuchFieldException e) {
                return new Pair<>(false, null);
            }
        });
    }

    /**
     * 获取指定类对象的声明的所有属性, 该方法会排除 JVM 规范下的辅助属性
     *
     * @param clazz 类对象
     * @return 声明的所有属性
     */
    public static List<Field> getDeclaredFields(Class<?> clazz) {
        Objects.requireNonNull(clazz, "类对象不允许为 null");

        return Arrays.stream(clazz.getDeclaredFields())

                // 排除 Java 类属性与序列化用的 ID 属性
                .filter(it -> !("class".equals(it.getName()) || "serialVersionUID".equals(it.getName())))

                // 排除各种 JVM 插入的属性
                .filter(it -> !it.getName().startsWith("this$") || !it.getName().startsWith("access$"))

                // 排除字节码生成的类带入的隐藏属性
                .filter(it -> !it.getName().startsWith("$"))

                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * 获取指定类对象的声明或继承的所有属性
     *
     * @param clazz 类对象
     * @return 声明或继承的所有属性
     */
    public static List<Field> getAllDeclaredFields(Class<?> clazz) {
        Objects.requireNonNull(clazz, "类对象不允许为 null");

        Map<String, Field> fields = new HashMap<>(16);

        Members.forEachClass(clazz, null, currentClass -> {
            // 当存在属性继承的情况时, 子类应当覆盖父类属性
            getDeclaredFields(currentClass).forEach(field -> fields.putIfAbsent(field.getName(), field));

            return new Pair<>(false, null);
        });

        return Lists.newImmutableArrayList(fields.values());
    }

    /**
     * 获取指定属性的值
     *
     * @param field    属性对象
     * @param instance 属性所属实例
     * @param <T>      属性类型
     * @return 属性值
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(Field field, Object instance) {
        Objects.requireNonNull(field, "属性实例不允许为 null");
        Objects.requireNonNull(instance, "属性所属对象不允许为 null");

        Members.accessible(field);

        try {
            return (T) field.get(instance);

        } catch (IllegalAccessException e) {
            throw Exceptions.unchecked(e);
        }
    }

    /**
     * 获取指定属性的值
     *
     * @param fieldName 属性名称
     * @param instance  属性所属实例
     * @param <T>       属性类型
     * @return 属性值
     */
    @SuppressWarnings("unchecked")
    public static <T> T get(String fieldName, Object instance) {
        Objects.requireNonNull(fieldName, "属性名称不允许为 null");
        Objects.requireNonNull(instance, "属性所属对象不允许为 null");

        return (T) getDeclaredField(fieldName, instance.getClass())
                .map(field -> get(field, instance))
                .orElse(null);
    }

    /**
     * 对指定的属性设置值
     *
     * @param field    属性对象
     * @param instance 属性所属实例
     * @param value    属性值
     */
    public static void set(Field field, Object instance, Object value) {
        Objects.requireNonNull(field, "属性实例不允许为 null");
        Objects.requireNonNull(instance, "属性所属对象不允许为 null");

        Members.accessible(field);

        try {
            field.set(instance, value);

        } catch (IllegalAccessException e) {
            throw Exceptions.unchecked(e);
        }
    }

    /**
     * 对指定的属性设置值
     *
     * @param fieldName 属性名称
     * @param instance  属性所属实例
     * @param value     属性值
     */
    public static void set(String fieldName, Object instance, Object value) {
        Objects.requireNonNull(fieldName, "属性名称不允许为 null");
        Objects.requireNonNull(instance, "实例不允许为 null");

        getDeclaredField(fieldName, instance.getClass()).ifPresent(field -> set(field, instance, value));
    }
}
