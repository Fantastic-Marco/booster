package com.zjkj.booster.owl.datacarrier;

import com.lmax.disruptor.EventHandler;
import com.zjkj.booster.common.datacarrier.ObjectEvent;
import com.zjkj.booster.owl.OriginType;
import com.zjkj.booster.owl.handle.ExceptionMessageHandler;
import com.zjkj.booster.owl.handle.GenericExceptionMessageHandler;
import com.zjkj.booster.owl.handle.MqAlertMessageHandler;
import com.zjkj.booster.owl.reporter.ExceptionMessageReporter;
import lombok.AllArgsConstructor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午2:29
 */
@AllArgsConstructor
public class ExceptionMessageConsumer implements EventHandler<ObjectEvent<ExceptionMessageEvent>> {
    private final ExceptionMessageReporter exceptionMessageReporter ;
    private static final Map<OriginType, ExceptionMessageHandler> MAP = new HashMap<>(2) ;
    static {
        MAP.putIfAbsent(OriginType.EXCEPTION , new GenericExceptionMessageHandler());
        MAP.putIfAbsent(OriginType.ALARM , new MqAlertMessageHandler());
    }
    @Override
    public void onEvent(final ObjectEvent<ExceptionMessageEvent> event, final long sequence, final boolean endOfBatch) {
        final var s = event.getEvent();
        Optional.ofNullable(MAP.get(s.type())).map(m -> m.apply(s)).ifPresent(this.exceptionMessageReporter);
    }
}
