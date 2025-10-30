package com.zjkj.booster.web.log;

import com.zjkj.booster.json.Json;
import com.zjkj.booster.util.tuple.Pair;
import com.zjkj.booster.web.config.BoosterWebProperties;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.CodeSignature;
import org.springframework.core.annotation.Order;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MultipartRequest;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


/**
 * @author qinkangdeid
 */
@Aspect
@Slf4j
@Order(-1)
public class ApiParameterLogger {
    private final BoosterWebProperties webProperties;

    public ApiParameterLogger(BoosterWebProperties webProperties) {
        this.webProperties = webProperties;
    }

    @Pointcut("@within(org.springframework.web.bind.annotation.RestController)" +
            "||@within(org.springframework.stereotype.Controller)")
    public void controller() {
    }

    @Pointcut(value = "@annotation(org.springframework.web.bind.annotation.PutMapping) " +
            "|| @annotation(org.springframework.web.bind.annotation.GetMapping) " +
            "|| @annotation(org.springframework.web.bind.annotation.PostMapping) " +
            "|| @annotation(org.springframework.web.bind.annotation.DeleteMapping) " +
            "|| @annotation(org.springframework.web.bind.annotation.RequestMapping)")
    public void method() {
    }

    /**
     * 前置通知————在控制器方法执行之前执行
     *
     * @param joinPoint 织入点
     */
    @Before(value = "controller() && method()")
    public void doBefore(JoinPoint joinPoint) {
        try {
            printMethodParameters(joinPoint);

        } catch (Exception unknownException) {
            log.warn("参数日志拦截器出现异常, 已捕获处理 (不影响处理流程)", unknownException);
        }
    }

    private void printMethodParameters(JoinPoint joinPoint) {
        // 接收到请求，记录请求内容
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (Objects.isNull(attributes)) {
            return;
        }

        HttpServletRequest request = attributes.getRequest();
        String uri = request.getRequestURI();

        // 获取方法参数, 这比从 Request 对象里获取更靠谱, 不需要操作数据流
        Object[] args = joinPoint.getArgs();
        String[] parameterNames = ((CodeSignature) joinPoint.getStaticPart().getSignature()).getParameterNames();

        // 获取请求头信息
        Map<String, Object> headers = webProperties.getApiLogging().getHeaders()
                .stream()
                .map(headerKey -> new Pair<>(headerKey, Optional.ofNullable(request.getHeader(headerKey)).orElse("")))
                .collect(Collectors.toMap(Pair::getVal0, Pair::getVal1));


        Map<String, Object> parameters = IntStream.range(0, args.length)
                .filter(a -> Objects.nonNull(parameterNames))
                .mapToObj(index -> new Pair<>(parameterNames[index], args[index]))
                .filter(entry -> Objects.nonNull(entry.getVal1()))
                .filter(entry -> !isServletClass(entry.getVal1()))
                .collect(Collectors.toMap(Pair::getVal0, Pair::getVal1));

        RequestInfo requestInfo = new RequestInfo()
                .setClazz(joinPoint.getSignature().getDeclaringType().getCanonicalName())
                .setClassMethod(joinPoint.getSignature().getName())
                .setMethod(request.getMethod())
                .setParams(parameters)
                .setHeaders(headers)
                .setUrl(uri);

        log.info("接口请求信息={}", Json.serialize(requestInfo));
    }

    private boolean isServletClass(Object obj) {
        Class<?> paramType = obj.getClass();
        return WebRequest.class.isAssignableFrom(paramType) ||
                ServletRequest.class.isAssignableFrom(paramType) ||
                MultipartRequest.class.isAssignableFrom(paramType) ||
                HttpSession.class.isAssignableFrom(paramType) ||
                ServletResponse.class.isAssignableFrom(paramType);
    }

    @Data
    @Accessors(chain = true)
    private static class RequestInfo {
        private String url;
        private String method;
        private String clazz;
        private String classMethod;
        private Map<String, Object> params;
        private Map<String, Object> headers;
    }
}
