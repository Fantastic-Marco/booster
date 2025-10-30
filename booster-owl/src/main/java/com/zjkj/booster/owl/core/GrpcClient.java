package com.zjkj.booster.owl.core;

import com.zjkj.booster.owl.config.GrpcProperties;
import com.zjkj.booster.owl.nacos.NacosHelper;
import com.zjkj.booster.owl.nacos.NacosNameResolverProvider;
import com.zjkj.booster.util.JVMUtil;
import io.grpc.ManagedChannel;
import io.grpc.NameResolverRegistry;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
class GrpcClient implements AutoCloseable {
    private final GrpcProperties properties;
    private final NacosHelper nacosHelper;
    private ManagedChannel channel;
    private final AtomicBoolean started = new AtomicBoolean(Boolean.FALSE);

    private final boolean nacosAuthority;

    GrpcClient(final GrpcProperties properties, final NacosHelper nacosHelper) {
        this.properties = properties;
        this.nacosHelper = nacosHelper;
        this.nacosAuthority = properties.nacosAuthority();
        this.connect();
        JVMUtil.shutdownHook(this::shutdown);
        if (started.get()) {
            if (log.isInfoEnabled()) {
                log.info("告警服务连接成功");
            }
        } else {
            log.warn("告警服务连接失败");
        }
    }

    ManagedChannel channel() {
        return this.channel;
    }

    @Override
    public void close() {
        this.shutdown();
    }

    private void connect() {
        if (this.nacosAuthority) {
            NameResolverRegistry.getDefaultRegistry().register(new NacosNameResolverProvider(this.nacosHelper));
        }
        if (!started.get() && Objects.isNull(this.channel)) {
            try {
                this.channel = this.getChannel();
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                this.started.set(Boolean.FALSE);
            }
            this.started.set(Boolean.TRUE);
        }
    }

    private ManagedChannel getChannel() {
        return this.getChannel(properties.url());
    }

    private ManagedChannel getChannel(final String target) {
        return NettyChannelBuilder.forTarget(target).usePlaintext().build();
    }

    private void shutdown() {
        if (this.started.get() && Objects.nonNull(channel)) {
            try {
                if (!channel.isShutdown()) {
                    channel.shutdownNow();
                }
                if (!channel.isTerminated()) {
                    channel.awaitTermination(10, TimeUnit.SECONDS);
                }
                this.started.set(Boolean.FALSE);
            } catch (Throwable t) {
                log.error(t.getMessage(), t);
            }
        }
    }
}
