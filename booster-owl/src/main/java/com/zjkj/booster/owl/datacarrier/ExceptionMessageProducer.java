package com.zjkj.booster.owl.datacarrier;

import com.lmax.disruptor.RingBuffer;
import com.zjkj.booster.common.datacarrier.ObjectEvent;
import lombok.AllArgsConstructor;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午2:27
 */
@AllArgsConstructor
public class ExceptionMessageProducer {
    private final RingBuffer<ObjectEvent<ExceptionMessageEvent>> buffer;


    public void send(final ExceptionMessageEvent message) {
        final var sequence = this.buffer.next();
        try {
            final var event = this.buffer.get(sequence);
            event.setEvent(message);
        } finally {
            this.buffer.publish(sequence);
        }
    }
}

