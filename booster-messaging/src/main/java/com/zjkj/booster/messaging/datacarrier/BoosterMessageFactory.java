package com.zjkj.booster.messaging.datacarrier;

import com.lmax.disruptor.EventFactory;
import com.zjkj.booster.common.datacarrier.ObjectEvent;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午5:38
 */
public class BoosterMessageFactory implements EventFactory<ObjectEvent<BoosterMessageEvent>> {
    /**
     * Implementations should instantiate an event object, with all memory already allocated where possible.
     *
     * @return T newly constructed event instance.
     */
    @Override
    public ObjectEvent<BoosterMessageEvent> newInstance() {
        return new ObjectEvent<>();
    }
}
