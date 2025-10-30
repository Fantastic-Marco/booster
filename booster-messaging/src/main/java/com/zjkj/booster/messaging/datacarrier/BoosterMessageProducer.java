package com.zjkj.booster.messaging.datacarrier;

import com.lmax.disruptor.RingBuffer;
import com.zjkj.booster.common.datacarrier.ObjectEvent;
import com.zjkj.booster.messaging.dto.MessageBody;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午5:42
 */
@Slf4j
@AllArgsConstructor
public class BoosterMessageProducer {
    private final RingBuffer<ObjectEvent<BoosterMessageEvent>> buffer;

    public void publish(final MessageBody message) {
        final var sequence = this.buffer.next();
        try {
            final var event = this.buffer.get(sequence);
            event.setEvent(new BoosterMessageEvent(message.getBody(), message.getCode(), message.getUser(), message.getParams()));
        } finally {
            this.buffer.publish(sequence);
        }
    }
}
