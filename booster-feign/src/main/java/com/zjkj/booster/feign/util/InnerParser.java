package com.zjkj.booster.feign.util;

import com.zjkj.booster.common.annotation.api.InnerApi;
import feign.MethodMetadata;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.core.annotation.AnnotationUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author zhongym
 */
public class InnerParser {
    private static final ConcurrentMap<MethodMetadata, InnerValue> CACHE = new ConcurrentHashMap<>(64);

    public static InnerApi findInnerApi(MethodMetadata metadata) {
        return CACHE.computeIfAbsent(metadata, InnerParser::parse)
                .getInner();
    }

    public static boolean isInnerApi(MethodMetadata metadata) {
        return findInnerApi(metadata) != null;
    }

    private static InnerValue parse(MethodMetadata metadata) {
        // 方法 @Inner
        InnerApi inner = AnnotationUtils.findAnnotation(metadata.method(), InnerApi.class);
        if (inner != null) {
            return new InnerValue(inner);
        }
        // 类 @Inner
        InnerApi controllerInner = AnnotationUtils.findAnnotation(metadata.targetType(), InnerApi.class);
        if (controllerInner != null) {
            return new InnerValue(controllerInner);
        }
        return InnerValue.NULL;
    }


    @Getter
    @AllArgsConstructor
    private static class InnerValue {
        private static final InnerValue NULL = new InnerValue(null);

        private InnerApi inner;
    }
}
