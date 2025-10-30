package com.zjkj.booster.util.reflect;

import com.zjkj.booster.common.exception.Exceptions;
import com.zjkj.booster.util.tuple.Pair;
import com.zjkj.booster.util.Strings;
import com.zjkj.booster.util.spring.bean.Beans;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.IntFunction;
import java.util.stream.Collectors;


/**
 * 对方法对象进行元编程的工具
 * <p>
 * 如果不熟悉元编程概念, 请谨慎使用该工具.
 * <p>
 * 此外, 出于性能的考虑, 如果是获取 getter/setter 方法尽可能使用 {@link Beans} 代替本工具.
 *
 * @author itfinally
 */
public final class Methods {
    private static final String SETTER_PREFIX = "set";
    private static final String GETTER_PREFIX = "get";
    private static final String IS_PREFIX = "is";

    private Methods() {
    }

    /**
     * 获取指定类对象的声明的所有方法对象
     * <p>
     * 注意当出现泛型方法的重载时, 原泛型方法并不会消除, 而是标记 volatile 并保留.
     * 请使用 {@link Modifier#isVolatile} 进行判断.
     *
     * @param clazz 类对象
     * @return 声明的所有方法对象
     */
    public static List<Method> getDeclaredMethods(Class<?> clazz) {
        Objects.requireNonNull(clazz, "类对象不允许为 null");

        return Arrays.stream(clazz.getDeclaredMethods())

                // 过滤所有重载后但被 JVM 留下来的基类或接口方法( 泛型方法被重写后原方法仍会被 jvm 保留 )
                .filter(it -> !Modifier.isVolatile(it.getModifiers()))

                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * 获取指定类对象的声明或继承的所有方法对象
     *
     * @param clazz 类对象
     * @return 声明或继承的所有方法对象
     */
    public static List<Method> getAllDeclaredMethods(Class<?> clazz) {
        Objects.requireNonNull(clazz, "类对象不允许为 null");

        List<Method> methods = new ArrayList<>();

        Members.forEachClass(clazz, null, currentClass -> {
            methods.addAll(getDeclaredMethods(currentClass));

            return new Pair<>(false, null);
        });

        return Collections.unmodifiableList(methods);
    }

    /**
     * 获取指定类对象上指定的方法对象, 无论声明亦或继承下来的方法均会搜索.
     *
     * @param clazz          类对象
     * @param methodName     方法名称
     * @param parameterTypes 参数类型
     * @return 找到方法时会返回方法对象, 否则返回 null
     */
    public static Optional<Method> getDeclaredMethod(Class<?> clazz, String methodName, Class<?>... parameterTypes) {
        Objects.requireNonNull(clazz, "类对象不允许为 null");
        Objects.requireNonNull(methodName, "方法名不允许为 null");
        Objects.requireNonNull(parameterTypes, "方法的参数类型列表不允许为 null");

        return Members.forEachClass(clazz, Optional.empty(), currentClass -> {
            try {
                return new Pair<>(true, Optional.of(currentClass.getDeclaredMethod(methodName, parameterTypes)));

            } catch (NoSuchMethodException e) {
                return new Pair<>(false, null);
            }
        });
    }

    /**
     * 调用指定方法.
     *
     * @param method     方法对象
     * @param instance   方法所属类的实例或类对象
     * @param parameters 方法参数
     * @param <T>        方法返回类型
     * @return 方法调用的返回值
     */
    @SuppressWarnings("unchecked")
    public static <T> T invoke(Method method, Object instance, Object... parameters) {
        Objects.requireNonNull(method, "方法对象不允许为 null");
        Objects.requireNonNull(instance, "方法所属实例不允许为 null");
        Objects.requireNonNull(parameters, "参数列表不允许为 null");

        Members.accessible(method);

        try {
            return (T) method.invoke(instance, parameters);

        } catch (IllegalAccessException | InvocationTargetException e) {
            throw Exceptions.unchecked(e);
        }
    }

    /**
     * 获取指定的方法对象并调用.
     *
     * @param methodName 方法名
     * @param instance   方法所属类的实例
     * @param parameters 方法参数
     * @param <T>        方法返回类型
     * @return 方法调用的返回值
     */
    public static <T> T getDeclaredMethodAndInvoke(String methodName, Object instance, Object... parameters) {
        Objects.requireNonNull(methodName, "方法名不允许为 null");
        Objects.requireNonNull(instance, "方法所属实例不允许为 null");
        Objects.requireNonNull(parameters, "参数列表不允许为 null");

        Class<?>[] parameterTypes = Arrays.stream(parameters)
                .map(it -> Objects.isNull(it) ? null : it.getClass())
                .toArray((IntFunction<Class<?>[]>) Class[]::new);

        Class<?> clazz = instance.getClass();

        Optional<Method> candidateMethod = getDeclaredMethod(clazz, methodName, parameterTypes);

        return candidateMethod
                .map(method -> Methods.<T>invoke(method, instance, parameters))
                .orElse(null);
    }

    /**
     * 获取属性对应的 getter 方法
     *
     * @param field 属性对象
     * @return getter 方法的方法对象, 获取不到时返回 null
     */
    public static Optional<Method> findGetter(Field field) {
        Objects.requireNonNull(field, "属性对象不可为 null");

        Class<?> clazz = field.getDeclaringClass();

        String capitalizedName = Strings.capitalize(field.getName());

        Optional<Method> candidateGetter = getDeclaredMethod(clazz, GETTER_PREFIX + capitalizedName);

        if (candidateGetter.isEmpty()) {
            candidateGetter = getDeclaredMethod(clazz, IS_PREFIX + capitalizedName);
        }

        return candidateGetter;
    }

    /**
     * 获取属性对应的 setter 方法
     *
     * @param field 属性对象
     * @return setter 方法的方法对象
     */
    public static Optional<Method> findSetter(Field field) {
        Objects.requireNonNull(field, "属性对象不可为 null");

        Class<?> clazz = field.getDeclaringClass();

        String capitalizedName = Strings.capitalize(field.getName());

        return getDeclaredMethod(clazz, SETTER_PREFIX + capitalizedName, field.getType());
    }
}
