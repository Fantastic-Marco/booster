package com.zjkj.booster.canal.util;


import com.zjkj.booster.canal.listener.DmlCanalEventListener;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GenericUtil <T>{

    private static final Map<Class<? extends DmlCanalEventListener>, Class> CACHE = new ConcurrentHashMap<>();

    private GenericUtil() {
    }

    public static <T> Class<T> getCanalHandleEntityClass(DmlCanalEventListener<?> object) {
        final var eventClass = object.getClass();
        var tableClass = CACHE.get(eventClass);
        if (tableClass == null) {
            Type[] interfacesTypes = eventClass.getGenericInterfaces();
            for (Type t : interfacesTypes) {
                return CACHE.computeIfAbsent(eventClass, fn -> (Class<T>) ((ParameterizedType) t).getActualTypeArguments()[0]);
            }
        }
        return tableClass;
    }
}