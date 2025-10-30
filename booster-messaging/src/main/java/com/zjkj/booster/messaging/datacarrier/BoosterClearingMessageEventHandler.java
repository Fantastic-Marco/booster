package com.zjkj.booster.messaging.datacarrier;

import com.lmax.disruptor.EventHandler;
import com.zjkj.booster.common.datacarrier.ObjectEvent;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午5:51
 */
public class BoosterClearingMessageEventHandler implements EventHandler<ObjectEvent<BoosterMessageEvent>> {
    @Override
    public void onEvent(final ObjectEvent<BoosterMessageEvent> event, final long sequence, final boolean endOfBatch) {
        event.clear();
    }
}
