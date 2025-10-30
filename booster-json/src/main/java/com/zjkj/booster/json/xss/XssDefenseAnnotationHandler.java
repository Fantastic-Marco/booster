package com.zjkj.booster.json.xss;

import com.zjkj.booster.common.annotation.XssDefense;
import com.zjkj.booster.json.jackson.annotation.AnnotationJacksonHandler;

/**
 * @author zhongym
 */
public class XssDefenseAnnotationHandler implements AnnotationJacksonHandler {

    @Override
    public Class<XssDefense> annotation() {
        return XssDefense.class;
    }

    @Override
    public Class<XssDefenseDeserializer> deserializer() {
        return XssDefenseDeserializer.class;
    }
}