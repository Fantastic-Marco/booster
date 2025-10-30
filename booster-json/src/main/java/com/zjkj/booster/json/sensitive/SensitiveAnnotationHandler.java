package com.zjkj.booster.json.sensitive;

import com.zjkj.booster.common.annotation.Sensitive;
import com.zjkj.booster.json.jackson.annotation.AnnotationJacksonHandler;

/**
 * 脱敏
 * @author zhongym
 */
public class SensitiveAnnotationHandler implements AnnotationJacksonHandler {

    @Override
    public Class<Sensitive> annotation() {
        return Sensitive.class;
    }

    @Override
    public Class<SensitiveSerializer> serializer() {
        return SensitiveSerializer.class;
    }
}