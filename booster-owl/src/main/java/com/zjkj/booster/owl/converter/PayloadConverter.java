package com.zjkj.booster.owl.converter;

import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.google.protobuf.Any;
import com.zjkj.booster.owl.*;
import com.zjkj.booster.owl.domain.GenericExceptionMessage;
import com.zjkj.booster.owl.domain.MqAlertMessage;
import com.zjkj.booster.owl.exception.MQException;
import lombok.experimental.UtilityClass;
import org.aspectj.lang.Signature;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午5:16
 */
@UtilityClass
public class PayloadConverter {
    public ExceptionPayload ofMq(final GenericExceptionMessage message) {
        final var e = message.getException();
        MQException mqE = (MQException) e;
        final var build = ExceptionPayload.newBuilder();
        build
                .setSwTraceId(message.getSwTraceId())
                .setTraceId(message.getTraceId())
                .setExceptionMessage(e.getMessage())
                .setTime(message.getTime())
                .setType(ReportType.MQ)
                .setServiceName(SpringUtil.getProperty("spring.application.name"));
        final var mqBuilder = MqExceptionPayload.newBuilder().setEnv(mqE.getVhost());
        if (StrUtil.isNotBlank(mqE.getQueue())) {
            mqBuilder.setConsumer(mqE.getQueue());
        } else {
            mqBuilder.setProducer(mqE.getExchange());
        }
        return build.setMessage(Any.pack(mqBuilder.build())).build();
    }

    public ExceptionPayload ofHttp(final GenericExceptionMessage message) {
        final var e = message.getException();
        final var build = ExceptionPayload.newBuilder();
        build
                .setSwTraceId(message.getSwTraceId())
                .setTraceId(message.getTraceId())
                .setExceptionMessage(e.getMessage())
                .setTime(message.getTime())
                .setType(ReportType.HTTP)
                .setServiceName(SpringUtil.getProperty("spring.application.name"))
                .setExceptionMessage(ExceptionUtil.getRootCauseMessage(e))
        ;
        final var joinPoint = message.getJoinPoint();
        final var request = message.getRequest();
        Signature signature = joinPoint.getSignature();
        String servletPath = request.getServletPath();
        String queryString = request.getQueryString();
        final var httpBuilder = HttpExceptionPayload.newBuilder();
        httpBuilder.setUri(request.getContextPath().concat(servletPath))
                .setMethod(request.getMethod())
                .setGetArg(StrUtil.isEmpty(queryString) ? "" : queryString)
                .setArg(JSONUtil.toJsonStr(joinPoint.getArgs()))
                .setClassMethod(signature.getDeclaringTypeName().concat(".").concat(signature.getName()))
                .setException(ExceptionUtil.stacktraceToString(e, 65535));
        return build.setMessage(Any.pack(httpBuilder.build())).build();
    }

    public MqAlertPayload ofMqAlert(final MqAlertMessage message) {
        return MqAlertPayload.newBuilder()
                .setAlarmReason(message.getAlarmReason())
                .setExchange(message.getExchange())
                .setQueue(message.getQueue())
                .setVhost(message.getVhost()).build();
    }
}
