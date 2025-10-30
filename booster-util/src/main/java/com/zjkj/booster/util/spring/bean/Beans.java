package com.zjkj.booster.util.spring.bean;

import com.zjkj.booster.util.collection.Collections;
import com.zjkj.booster.util.reflect.Fields;
import com.zjkj.booster.util.reflect.Methods;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 实体工具, 提供带有缓存加速的反射操作.
 *
 * @author itfinally
 */
public final class Beans {
    private static final ConcurrentMap<Class<?>, Map<String, JavaBeanInfo>> BEAN_INFO = new ConcurrentHashMap<>();

    private Beans() {
    }

    /**
     * 对象转MAP
     * @param source 目标对象实例
     * @return MAP
     */
    public static Map<String, Object> toMap(final Object source) {
        final var beanInfo = getBeanInfo(source.getClass());
        final Map<String, Object> objectMap = new HashMap<>(beanInfo.size());
        beanInfo.forEach((k, v) -> objectMap.putIfAbsent(k, v.getValue(source)));
        return objectMap;
    }

    /**
     * 获取实体属性及其相关 getter/setter 方法, 并返回属性哈希表
     *
     * @param beanClass 实体类对象
     * @return 属性表, 其 Key 为属性名称, value 为属性及其 getter/setter
     */
    public static Map<String, JavaBeanInfo> getBeanInfo(Class<?> beanClass) {
        if (!BEAN_INFO.containsKey(beanClass)) {
            List<Field> fields = Fields.getAllDeclaredFields(beanClass);
            Map<String, JavaBeanInfo> beanInfo = fields.stream()
                    .map(field -> new JavaBeanInfo(field,
                            Methods.findGetter(field).orElse(null),
                            Methods.findSetter(field).orElse(null)))
                    .collect(Collectors.toMap(it -> it.getField().getName(), it -> it));
            BEAN_INFO.putIfAbsent(beanClass, Collections.unmodifiableMap(beanInfo));
        }
        return BEAN_INFO.get(beanClass);
    }

    /**
     * 此方法仅仅是对 Spring 的实体复制工具进行一次封装, 目前没有必要对反射的性能过于苛刻而自建一套实体复制工具.
     * 该工具对 Spring 工具封装一层以便在 Stream 内使用.
     *
     * @param source 数据源
     * @param target 目标实体
     * @param <T>    目标实体类型
     * @return 目标实体
     */
    public static <T> T copyValue(Object source, T target) {
        BeanUtils.copyProperties(source, target);
        return target;
    }

    public static <T, S> List<T> copyList(List<S> sources, Supplier<T> targetSupplier) {
        if (sources == null) {
            return List.of();
        }
        return sources.stream()
                .map(source -> {
                    return copyValue(source, targetSupplier.get());
                })
                .collect(Collectors.toList());
    }

    /**
     * 用source实体的属性值复制到target实体的属性值（忽略源实体的null值）
     *
     * @param source 数据源实体
     * @param target 目标实体
     * @param <T>    目标实体类型
     * @return 目标实体
     */
    public static <T> T copyIgnoreNull(Object source, T target) {
        BeanUtils.copyProperties(source, target, getNullPropertyNames(source));
        return target;
    }

    private static String[] getNullPropertyNames(Object source) {
        final BeanWrapper src = new BeanWrapperImpl(source);
        java.beans.PropertyDescriptor[] pds = src.getPropertyDescriptors();
        Set<String> emptyNames = new HashSet<String>();
        for (java.beans.PropertyDescriptor pd : pds) {
            Object srcValue = src.getPropertyValue(pd.getName());
            if (srcValue == null) {
                emptyNames.add(pd.getName());
            }
        }
        String[] result = new String[emptyNames.size()];
        return emptyNames.toArray(result);
    }
}
