package com.zjkj.booster.owl.handle;

import com.google.protobuf.Any;
import com.zjkj.booster.owl.datacarrier.ExceptionMessageEvent;
import com.zjkj.booster.owl.ReportPayload;
import com.zjkj.booster.owl.converter.PayloadConverter;
import com.zjkj.booster.owl.domain.MqAlertMessage;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午5:41
 */
public class MqAlertMessageHandler implements ExceptionMessageHandler {
    /**
     * Applies this function to the given argument.
     *
     * @param event the function argument
     * @return the function result
     */
    @Override
    public ReportPayload apply(final ExceptionMessageEvent event) {
        return this.map((MqAlertMessage) event);
    }

    private ReportPayload map(final MqAlertMessage message) {
        return ReportPayload.newBuilder().setData(Any.pack(PayloadConverter.ofMqAlert(message))).setType(message.type()).build();
    }
}
