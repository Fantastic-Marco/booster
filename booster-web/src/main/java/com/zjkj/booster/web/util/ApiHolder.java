package com.zjkj.booster.web.util;

import com.zjkj.booster.common.annotation.api.InnerApi;
import com.zjkj.booster.common.annotation.api.OpenApi;
import lombok.Getter;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.web.method.HandlerMethod;

import java.lang.annotation.Annotation;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author zhongym
 */
@Getter
public class ApiHolder {
    private static final ConcurrentMap<HandlerMethod, ApiHolder> CACHE = new ConcurrentHashMap<>(64);
    private static final ApiHolder NULL = new ApiHolder(null, null);

    private final InnerApi innerApi;
    private final OpenApi openApi;

    private ApiHolder(InnerApi innerApi, OpenApi openApi) {
        this.innerApi = innerApi;
        this.openApi = openApi;
    }

    public boolean isOpenApi() {
        return openApi != null;
    }

    public boolean isInnerApi() {
        return innerApi != null;
    }

    /**
     * 判断是否需要认证
     */
    public boolean apiAuth() {
        // openApi 不需要认证
        if (isOpenApi()) {
            return false;
        }
        // InnerApi配置不需要认证
        if (isInnerApi() && !innerApi.auth()) {
            return false;
        }
        // 其它情况都需要认证
        return true;
    }

    private static ApiHolder of(InnerApi innerApi, OpenApi openApi) {
        if (innerApi == null && openApi == null) {
            return NULL;
        }
        return new ApiHolder(innerApi, openApi);
    }

    private static ApiHolder ofNull() {
        return NULL;
    }

    /**
     * 解释api注解
     *
     * @param handler 处理器
     */
    public static ApiHolder getApiHolder(Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return ApiHolder.ofNull();
        }
        HandlerMethod handlerMethod = (HandlerMethod) handler;
        return CACHE.computeIfAbsent(handlerMethod, ApiHolder::parseInner);
    }


    private static ApiHolder parseInner(HandlerMethod handlerMethod) {
        InnerApi innerApi = findAnnotation(handlerMethod, InnerApi.class);
        OpenApi openApi = findAnnotation(handlerMethod, OpenApi.class);
        return ApiHolder.of(innerApi, openApi);
    }

    private static <A extends Annotation> A findAnnotation(HandlerMethod method, Class<A> annotationType) {
        // 方法
        A a = AnnotationUtils.findAnnotation(method.getMethod(), annotationType);
        if (a != null) {
            return a;
        }
        // 类
        return AnnotationUtils.findAnnotation(method.getBeanType(), annotationType);
    }
}
