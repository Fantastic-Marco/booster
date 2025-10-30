package com.zjkj.booster.config.nacos;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.alibaba.cloud.nacos.NacosConfigManager;
import com.alibaba.cloud.nacos.NacosConfigProperties;
import org.apache.commons.logging.Log;
import org.springframework.boot.BootstrapRegistry;
import org.springframework.boot.ConfigurableBootstrapContext;
import org.springframework.boot.context.config.*;
import org.springframework.boot.context.properties.bind.BindHandler;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.logging.DeferredLogFactory;
import org.springframework.core.Ordered;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/24 上午10:59
 */
public class BoosterNacosConfigDataLocationResolver implements ConfigDataLocationResolver<BoosterNacosConfigDataResource>, Ordered {

    /**
     * Prefix for Config Server imports.
     */
    public static final String PREFIX = "booster:";

    private final Log log;

    // support params

    private static final String NAMESPACE = "namespace";
    private static final String GROUP = "group";

    private static final String REFRESH_ENABLED = "refreshEnabled";

    private static final String PREFERENCE = "preference";

    public BoosterNacosConfigDataLocationResolver(DeferredLogFactory logFactory) {
        this.log = logFactory.getLog(getClass());
    }

    @Override
    public int getOrder() {
        return -1;
    }

    protected NacosConfigProperties loadProperties(
            ConfigDataLocationResolverContext context) {
        Binder binder = context.getBinder();
        BindHandler bindHandler = getBindHandler(context);

        NacosConfigProperties nacosConfigProperties;
        if (context.getBootstrapContext().isRegistered(NacosConfigProperties.class)) {
            nacosConfigProperties = context.getBootstrapContext()
                    .get(NacosConfigProperties.class);
        } else {
            nacosConfigProperties = binder
                    .bind("spring.cloud.nacos", Bindable.of(NacosConfigProperties.class),
                            bindHandler)
                    .map(properties -> binder
                            .bind(NacosConfigProperties.PREFIX,
                                    Bindable.ofInstance(properties), bindHandler)
                            .orElse(properties))
                    .orElseGet(() -> binder
                            .bind(NacosConfigProperties.PREFIX,
                                    Bindable.of(NacosConfigProperties.class), bindHandler)
                            .orElseGet(NacosConfigProperties::new));
        }
        return nacosConfigProperties;
    }

    private BindHandler getBindHandler(ConfigDataLocationResolverContext context) {
        return context.getBootstrapContext().getOrElse(BindHandler.class, null);
    }

    protected Log getLog() {
        return this.log;
    }

    @Override
    public boolean isResolvable(ConfigDataLocationResolverContext context,
                                ConfigDataLocation location) {
        if (!location.hasPrefix(getPrefix())) {
            return false;
        }
        return context.getBinder()
                .bind(NacosConfigProperties.PREFIX + ".enabled", Boolean.class)
                .orElse(true);
    }

    protected String getPrefix() {
        return PREFIX;
    }

    @Override
    public List<BoosterNacosConfigDataResource> resolve(
            ConfigDataLocationResolverContext context, ConfigDataLocation location)
            throws ConfigDataLocationNotFoundException,
            ConfigDataResourceNotFoundException {
        return Collections.emptyList();
    }

    @Override
    public List<BoosterNacosConfigDataResource> resolveProfileSpecific(
            ConfigDataLocationResolverContext resolverContext,
            ConfigDataLocation location, Profiles profiles)
            throws ConfigDataLocationNotFoundException {
        NacosConfigProperties properties = loadProperties(resolverContext);

        ConfigurableBootstrapContext bootstrapContext = resolverContext
                .getBootstrapContext();

        bootstrapContext.registerIfAbsent(NacosConfigProperties.class,
                BootstrapRegistry.InstanceSupplier.of(properties));

        registerConfigManager(properties, bootstrapContext);

        return loadConfigDataResources(location, profiles, properties);
    }

    private List<BoosterNacosConfigDataResource> loadConfigDataResources(
            ConfigDataLocation location, Profiles profiles,
            NacosConfigProperties properties) {
        List<BoosterNacosConfigDataResource> result = new ArrayList<>();
        URI uri = getUri(location, properties);

        if (StringUtils.isBlank(dataIdFor(uri))) {
            throw new IllegalArgumentException("dataId must be specified");
        }
        final var it = new BoosterNacosItemConfig();
        it
                .setNamespace(namespaceFor(uri, properties))
                .setGroup(groupFor(uri, properties))
                .setDataId(dataIdFor(uri)).setSuffix(suffixFor(uri, properties))
                .setRefreshEnabled(refreshEnabledFor(uri, properties))
                .setPreference(preferenceFor(uri));
        BoosterNacosConfigDataResource resource = new BoosterNacosConfigDataResource(properties,
                location.isOptional(), profiles, log, it);
        result.add(resource);
        return result;
    }

    private String preferenceFor(URI uri) {
        return getQueryMap(uri).get(PREFERENCE);
    }

    private URI getUri(ConfigDataLocation location, NacosConfigProperties properties) {
        String path = location.getNonPrefixedValue(getPrefix());
        if (StringUtils.isBlank(path)) {
            path = "/";
        }
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        String uri = properties.getServerAddr() + path;
        return getUri(uri);
    }

    private void registerConfigManager(NacosConfigProperties properties,
                                       ConfigurableBootstrapContext bootstrapContext) {
        if (!bootstrapContext.isRegistered(NacosConfigManager.class)) {
            bootstrapContext.register(NacosConfigManager.class,
                    BootstrapRegistry.InstanceSupplier.of(new NacosConfigManager(properties)));
        }
    }

    private URI getUri(String uris) {
        if (!uris.startsWith("http://") && !uris.startsWith("https://")) {
            uris = "http://" + uris;
        }
        URI uri;
        try {
            uri = new URI(uris);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("illegal URI: " + uris);
        }
        return uri;
    }

    private String groupFor(URI uri, NacosConfigProperties properties) {
        Map<String, String> queryMap = getQueryMap(uri);
        return queryMap.containsKey(GROUP) ? queryMap.get(GROUP) : properties.getGroup();
    }

    private String namespaceFor(URI uri, NacosConfigProperties properties) {
        Map<String, String> queryMap = getQueryMap(uri);
        return queryMap.containsKey(NAMESPACE) ? queryMap.get(NAMESPACE) : properties.getGroup();
    }

    private Map<String, String> getQueryMap(URI uri) {
        String query = uri.getQuery();
        if (StringUtils.isBlank(query)) {
            return Collections.emptyMap();
        }
        Map<String, String> result = new HashMap<>(4);
        for (String entry : query.split("&")) {
            String[] kv = entry.split("=");
            if (kv.length == 2) {
                result.put(kv[0], kv[1]);
            }
        }
        return result;
    }

    private String suffixFor(URI uri, NacosConfigProperties properties) {
        String dataId = dataIdFor(uri);
        if (dataId != null && dataId.contains(".")) {
            return dataId.substring(dataId.lastIndexOf('.') + 1);
        }
        return properties.getFileExtension();
    }

    private boolean refreshEnabledFor(URI uri, NacosConfigProperties properties) {
        Map<String, String> queryMap = getQueryMap(uri);
        return queryMap.containsKey(REFRESH_ENABLED)
                ? Boolean.parseBoolean(queryMap.get(REFRESH_ENABLED))
                : properties.isRefreshEnabled();
    }

    private String dataIdFor(URI uri) {
        String path = uri.getPath();
        // notice '/'
        if (path == null || path.length() <= 1) {
            return StringUtils.EMPTY;
        }
        if (path.startsWith("_")) {
            path = path.substring(1) ;
        }
        if (path.startsWith("-")) {
            path = path.substring(1) ;
        }
        String[] parts = path.substring(1).split("/");
        if (parts.length != 1) {
            throw new IllegalArgumentException("illegal dataId");
        }
        return parts[0];
    }
}
