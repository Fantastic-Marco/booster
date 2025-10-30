package com.zjkj.booster.json.jackson.annotation;

import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;

import java.lang.annotation.Annotation;

/**
 * @author zhongym
 */
public interface AnnotationJacksonHandler {
    /**
     * 自定义注解
     *
     * @return
     */
    Class<? extends Annotation> annotation();

    /**
     * 自定义注解序列化器
     *
     * @return JsonSerializer.class 或者 JsonSerializer实例
     */
    default Object serializer() {
        return null;
    }


    /**
     * 自定义注解反序列化器
     *
     * @return JsonDeserializer.class 或者 JsonDeserializer实例
     */
    default Object deserializer() {
        return null;
    }


}
