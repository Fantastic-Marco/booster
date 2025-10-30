package com.zjkj.booster.owl.handle;

import com.google.protobuf.Any;
import com.zjkj.booster.owl.datacarrier.ExceptionMessageEvent;
import com.zjkj.booster.owl.ExceptionPayload;
import com.zjkj.booster.owl.ReportPayload;
import com.zjkj.booster.owl.converter.PayloadConverter;
import com.zjkj.booster.owl.domain.GenericExceptionMessage;
import com.zjkj.booster.owl.exception.MQException;
import com.zjkj.booster.owl.exception.NotAlarmException;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/26 下午6:20
 */
public class GenericExceptionMessageHandler implements ExceptionMessageHandler {

    /**
     * 异常消息
     *
     * @param message 异常
     * @return 消息实体
     */
    @Override
    public ReportPayload apply(final ExceptionMessageEvent message) {
        return this.map((GenericExceptionMessage) message.source());
    }

    private ExceptionPayload mq(final GenericExceptionMessage message) {
        return PayloadConverter.ofMq(message);
    }

    private ExceptionPayload http(final GenericExceptionMessage message) {
        return PayloadConverter.ofHttp(message);
    }

    private ReportPayload map(final GenericExceptionMessage message) {
        final var e = message.getException();
        if (e instanceof MQException) {
            return ReportPayload.newBuilder().setData(Any.pack(mq(message))).setType(message.type()).build() ;
        }
        //是NotAlarmException异常则不做任何处理
        if (e instanceof NotAlarmException) {
            return null;
        }
        return ReportPayload.newBuilder().setData(Any.pack(http(message))).setType(message.type()).build() ;
    }
}
