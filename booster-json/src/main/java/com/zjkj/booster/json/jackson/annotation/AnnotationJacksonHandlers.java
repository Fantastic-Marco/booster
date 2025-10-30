package com.zjkj.booster.json.jackson.annotation;

import com.fasterxml.jackson.databind.introspect.Annotated;
import com.zjkj.booster.json.sensitive.SensitiveAnnotationHandler;
import com.zjkj.booster.json.xss.XssDefenseAnnotationHandler;

import java.util.*;

/**
 * @author zhongym
 */
public class AnnotationJacksonHandlers {
    private static final List<AnnotationJacksonHandler> ANNOTATION_HANDLERS = Collections.synchronizedList(new ArrayList<>());

    static {
        // spi加载自定义注解处理器
        ServiceLoader<AnnotationJacksonHandler> loader = ServiceLoader.load(AnnotationJacksonHandler.class);
        for (AnnotationJacksonHandler handler : loader) {
            register(handler);
        }

        // 注册默认注解处理器
        register(new SensitiveAnnotationHandler());
        register(new XssDefenseAnnotationHandler());
    }

    /**
     * 注册注解处理器
     *
     * @param handler 注解处理器
     */
    public static void register(AnnotationJacksonHandler handler) {
        ANNOTATION_HANDLERS.add(handler);
    }


    /**
     * 匹配自定义注解序列化器
     *
     * @param am 注解元数据
     * @return 序列化器
     */
    public static Object findSerializer(final Annotated am) {
        for (AnnotationJacksonHandler handler : ANNOTATION_HANDLERS) {
            var annotation = am.getAnnotation(handler.annotation());
            if (Objects.nonNull(annotation) && handler.serializer() != null) {
                return handler.serializer();
            }
        }
        return null;
    }

    /**
     * 匹配自定义注解反序列化器
     *
     * @param am 注解元数据
     * @return 反序列化器
     */
    public static Object findDeserializer(final Annotated am) {
        for (AnnotationJacksonHandler handler : ANNOTATION_HANDLERS) {
            var annotation = am.getAnnotation(handler.annotation());
            if (Objects.nonNull(annotation) && handler.deserializer() != null) {
                return handler.deserializer();
            }
        }
        return null;
    }

}
