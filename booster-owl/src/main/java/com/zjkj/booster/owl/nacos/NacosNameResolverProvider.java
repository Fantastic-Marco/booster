package com.zjkj.booster.owl.nacos;

import com.google.common.base.Preconditions;
import io.grpc.NameResolver;
import io.grpc.NameResolverProvider;

import java.net.URI;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/6/2 上午11:27
 */
public class NacosNameResolverProvider extends NameResolverProvider {
    private final NacosHelper nacosHelper;
    private static final String SCHEME = "nacos";

    public NacosNameResolverProvider(final NacosHelper nacosHelper) {
        this.nacosHelper = nacosHelper;
    }

    /**
     * Creates a {@link NameResolver} for the given target URI, or {@code null} if the given URI
     * cannot be resolved by this factory. The decision should be solely based on the scheme of the
     * URI.
     *
     * @param targetUri the target URI to be resolved, whose scheme must not be {@code null}
     * @param args      other information that may be useful
     * @since 1.21.0
     * // nacos://${serviceName}
     */
    @Override
    public NameResolver newNameResolver(final URI targetUri, final NameResolver.Args args) {
        final var targetPath = Preconditions.checkNotNull(targetUri.toString(), "targetPath");
        Preconditions.checkArgument(targetPath.startsWith(SCHEME),
                "the path component (%s) of the target (%s) must start with 'nacos'", targetPath, targetUri);
        final var serviceName = Preconditions.checkNotNull(targetPath.split("//")[1], "serviceName");
        return new NacosNameResolver(targetUri.getAuthority(), serviceName, nacosHelper);
    }

    /**
     * Whether this provider is available for use, taking the current environment into consideration.
     * If {@code false}, no other methods are safe to be called.
     *
     * @since 1.0.0
     */
    @Override
    protected boolean isAvailable() {
        return Boolean.TRUE;
    }

    /**
     * A priority, from 0 to 10 that this provider should be used, taking the current environment into
     * consideration. 5 should be considered the default, and then tweaked based on environment
     * detection. A priority of 0 does not imply that the provider wouldn't work; just that it should
     * be last in line.
     *
     * @since 1.0.0
     */
    @Override
    protected int priority() {
        return 10;
    }

    @Override
    public String getDefaultScheme() {
        return SCHEME;
    }
}
