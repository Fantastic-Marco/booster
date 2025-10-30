package com.zjkj.booster.owl.datacarrier;


import com.lmax.disruptor.EventHandler;
import com.zjkj.booster.common.datacarrier.ObjectEvent;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/26 下午5:41
 */
public class ClearingExceptionMessageEventHandler implements EventHandler<ObjectEvent<ExceptionMessageEvent>> {
    @Override
    public void onEvent(final ObjectEvent<ExceptionMessageEvent> event, final long sequence, final boolean endOfBatch) {
        event.clear();
    }
}
