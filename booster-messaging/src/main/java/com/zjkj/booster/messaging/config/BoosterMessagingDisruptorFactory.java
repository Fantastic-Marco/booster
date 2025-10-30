package com.zjkj.booster.messaging.config;

import com.lmax.disruptor.BlockingWaitStrategy;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.zjkj.booster.common.datacarrier.ObjectEvent;
import com.zjkj.booster.messaging.datacarrier.*;
import com.zjkj.booster.messaging.context.BoosterMessagingListenerContext;
import com.zjkj.booster.util.JVMUtil;
import com.zjkj.booster.util.thread.NamedThreadFactory;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午6:34
 */
class BoosterMessagingDisruptorFactory {
    private final AtomicBoolean started = new AtomicBoolean(Boolean.FALSE);
    private volatile Disruptor<ObjectEvent<BoosterMessageEvent>> disruptor;
    private BoosterMessageProducer producer;

    BoosterMessagingDisruptorFactory(BoosterMessagingListenerContext boosterMessagingListenerContext) {
        this.init(boosterMessagingListenerContext);
    }

    BoosterMessageProducer producer() {
        return this.producer;
    }

    private void init(final BoosterMessagingListenerContext boosterMessagingListenerContext) {
        if (started.get() || Objects.nonNull(this.disruptor)) {
            return;
        }
        this.disruptor = new Disruptor<>(
                new BoosterMessageFactory(),
                1024 * 4,
                new NamedThreadFactory("rabbit-messaging-worker-", Boolean.TRUE),
                ProducerType.MULTI,
                new BlockingWaitStrategy()
        );
        this.disruptor
                .handleEventsWith(new BoosterMessageConsumer(boosterMessagingListenerContext))
                .then(new BoosterClearingMessageEventHandler())
        ;
        this.disruptor.start();
        this.producer = new BoosterMessageProducer(this.disruptor.getRingBuffer());
        JVMUtil.shutdownHook(this::shutdown);
        started.set(Boolean.TRUE);
    }

    private void shutdown() {
        if (started.get() || Objects.nonNull(this.disruptor)) {
            this.disruptor.shutdown();
        }
    }
}
