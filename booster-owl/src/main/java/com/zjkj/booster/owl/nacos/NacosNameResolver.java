package com.zjkj.booster.owl.nacos;

import com.alibaba.nacos.api.naming.pojo.Instance;
import com.zjkj.booster.util.collection.Collections;
import com.zjkj.booster.util.collection.Lists;
import io.grpc.EquivalentAddressGroup;
import io.grpc.NameResolver;
import io.grpc.Status;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/6/2 上午10:16
 */
@Slf4j
public class NacosNameResolver extends NameResolver {
    private final String authority;
    private final String serviceName;
    private final NacosHelper nacosHelper;
    private Listener2 listener;

    public NacosNameResolver(final String authority, final String serviceName, final NacosHelper nacosHelper) {
        this.authority = authority;
        this.serviceName = serviceName;
        this.nacosHelper = nacosHelper;
    }

    /**
     * Returns the authority used to authenticate connections to servers.  It <strong>must</strong> be
     * from a trusted source, because if the authority is tampered with, RPCs may be sent to the
     * attackers which may leak sensitive user data.
     *
     * <p>An implementation must generate it without blocking, typically in line, and
     * <strong>must</strong> keep it unchanged. {@code NameResolver}s created from the same factory
     * with the same argument must return the same authority.
     *
     * @since 1.0.0
     */
    @Override
    public String getServiceAuthority() {
        return this.authority;
    }

    /**
     * Stops the resolution. Updates to the Listener will stop.
     *
     * @since 1.0.0
     */
    @Override
    public void shutdown() {
    }


    /**
     * Starts the resolution.
     *
     * @param listener used to receive updates on the target
     * @since 1.21.0
     */
    @Override
    public void start(final Listener2 listener) {
        this.listener = listener;
        this.subscribe();
        this.resolve();
    }

    /**
     * Re-resolve the name.
     *
     * <p>Can only be called after {@link #start} has been called.
     *
     * <p>This is only a hint. Implementation takes it as a signal but may not start resolution
     * immediately. It should never throw.
     *
     * <p>The default implementation is no-op.
     *
     * @since 1.0.0
     */
    @Override
    public void refresh() {
        super.refresh();
        resolve();
    }

    private void subscribe() {
        this.nacosHelper.subscribe(this.serviceName, e -> this.resolve());
    }

    private void resolve() {
        this.listener.onResult(this.doResolve());
    }

    private ResolutionResult doResolve() {
        final var builder = ResolutionResult.newBuilder();
        final var instances = this.nacosHelper.getAllAvailableInstances(this.serviceName);
        if (Collections.isEmpty(instances)) {
            builder.setServiceConfig(ConfigOrError.fromError(Status.NOT_FOUND));
            log.error(String.format("获取服务[%s]实例失败", this.serviceName));
            return builder.build();
        }
        return builder.setAddresses(Lists.newArrayList(this.addressGroup(instances))).build();
    }

    private EquivalentAddressGroup addressGroup(final List<Instance> instances) {
        return new EquivalentAddressGroup(instances.stream().map(this::socketAddress).collect(Collectors.toUnmodifiableList()));
    }

    private SocketAddress socketAddress(final Instance instance) {
        return new InetSocketAddress(instance.getIp(), instance.getPort());
    }
}
