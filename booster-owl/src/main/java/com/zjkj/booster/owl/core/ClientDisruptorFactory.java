package com.zjkj.booster.owl.core;

import com.lmax.disruptor.BlockingWaitStrategy;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.zjkj.booster.common.datacarrier.ObjectEvent;
import com.zjkj.booster.owl.datacarrier.*;
import com.zjkj.booster.owl.reporter.ExceptionMessageReporter;
import com.zjkj.booster.util.JVMUtil;
import com.zjkj.booster.util.thread.NamedThreadFactory;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/26 下午5:43
 */
class ClientDisruptorFactory {
    private final AtomicBoolean started = new AtomicBoolean(Boolean.FALSE);
    private volatile Disruptor<ObjectEvent<ExceptionMessageEvent>> disruptor;
    private ExceptionMessageProducer producer;

    ClientDisruptorFactory(final ExceptionMessageReporter reporter) {
        this.init(reporter);
    }

    void init(final ExceptionMessageReporter reporter) {
        if (started.get() || Objects.nonNull(this.disruptor)) {
            return;
        }
        this.disruptor = new Disruptor<>(
                new ExceptionMessageFactory(),
                1024 * 4,
                new NamedThreadFactory("owl-grpc-worker-", Boolean.TRUE),
                ProducerType.MULTI,
                new BlockingWaitStrategy()
        );
        this.disruptor
                .handleEventsWith(new ExceptionMessageConsumer(reporter))
                .then(new ClearingExceptionMessageEventHandler())
        ;
        this.disruptor.start();
        this.producer = new ExceptionMessageProducer(this.disruptor.getRingBuffer());
        JVMUtil.shutdownHook(this::shutdown);
        started.set(Boolean.TRUE);
    }

    ExceptionMessageProducer producer() {
        return this.producer;
    }

    void shutdown() {
        if (started.get() || Objects.nonNull(this.disruptor)) {
            this.disruptor.shutdown();
        }
    }
}
