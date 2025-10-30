package com.zjkj.booster.oss.jackson;

import com.zjkj.booster.common.annotation.ConvertOssPath;
import com.zjkj.booster.json.jackson.annotation.AnnotationJacksonHandler;

import java.lang.annotation.Annotation;

/**
 * @author zhongym
 */
public class ConvertOssPathAnnotationHandler implements AnnotationJacksonHandler {

    @Override
    public Class<? extends Annotation> annotation() {
        return ConvertOssPath.class;
    }

    @Override
    public Class<ConvertOssPathSerializer> serializer() {
        return ConvertOssPathSerializer.class;
    }

    @Override
    public Class<ConvertOssPathDeserializer> deserializer() {
        return ConvertOssPathDeserializer.class;
    }

}