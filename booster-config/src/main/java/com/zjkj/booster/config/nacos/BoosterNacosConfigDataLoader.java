package com.zjkj.booster.config.nacos;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.nacos.NacosConfigManager;
import com.alibaba.cloud.nacos.NacosConfigProperties;
import com.alibaba.cloud.nacos.NacosPropertySourceRepository;
import com.alibaba.cloud.nacos.client.NacosPropertySource;
import com.alibaba.cloud.nacos.configdata.ConfigPreference;
import com.alibaba.cloud.nacos.parser.NacosDataParserHandler;
import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.exception.NacosException;
import com.zjkj.booster.common.exception.UncheckedException;
import com.zjkj.booster.util.spring.bean.Beans;
import org.apache.commons.logging.Log;
import org.springframework.boot.context.config.ConfigData;
import org.springframework.boot.context.config.ConfigDataLoader;
import org.springframework.boot.context.config.ConfigDataLoaderContext;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.logging.DeferredLogFactory;
import org.springframework.core.env.PropertySource;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static com.alibaba.cloud.nacos.configdata.ConfigPreference.LOCAL;
import static com.alibaba.cloud.nacos.configdata.ConfigPreference.REMOTE;
import static org.springframework.boot.context.config.ConfigData.Option.*;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/24 上午11:16
 */
public class BoosterNacosConfigDataLoader implements ConfigDataLoader<BoosterNacosConfigDataResource> {
    private final Log log;
    private final Map<String, ConfigService> configServiceMap = new ConcurrentHashMap<>();
    private final Map<String, NacosConfigProperties> nacosConfigPropertiesMap = new ConcurrentHashMap<>();

    public BoosterNacosConfigDataLoader(DeferredLogFactory logFactory) {
        this.log = logFactory.getLog(getClass());
    }

    @Override
    public ConfigData load(ConfigDataLoaderContext context,
                           BoosterNacosConfigDataResource resource) {
        return doLoad(context, resource);
    }


    public ConfigData doLoad(ConfigDataLoaderContext context,
                             BoosterNacosConfigDataResource resource) {
        try {
            BoosterNacosItemConfig config = resource.getConfig();
            NacosConfigProperties properties = getBean(context,
                    NacosConfigProperties.class);
            final var namespace = config.getNamespace();
            ConfigService configService;
            // 如果不是同一个namespace
            if (!StrUtil.equalsIgnoreCase(properties.getNamespace(), namespace)) {
                properties = this.getNacosConfigProperties(properties, namespace);
                configService = this.getConfigService(properties, namespace);
            } else {
                configService = getBean(context, NacosConfigManager.class)
                        .getConfigService();
            }

            // pull config from nacos
            List<PropertySource<?>> propertySources = pullConfig(configService,
                    config.getGroup(), config.getDataId(), config.getSuffix(),
                    properties.getTimeout());

            NacosPropertySource propertySource = new NacosPropertySource(propertySources,
                    config.getGroup(), config.getDataId(), new Date(),
                    config.isRefreshEnabled());

            NacosPropertySourceRepository.collectNacosPropertySource(propertySource);

            return new ConfigData(propertySources, getOptions(context, resource));
        } catch (Exception e) {
            log.warn("Error getting properties from nacos: " + resource, e);
            if (!resource.isOptional()) {
                throw new ConfigDataResourceNotFoundException(resource, e);
            }
        }
        return null;
    }

    private ConfigData.Option[] getOptions(ConfigDataLoaderContext context,
                                           BoosterNacosConfigDataResource resource) {
        List<ConfigData.Option> options = new ArrayList<>();
        options.add(IGNORE_IMPORTS);
        options.add(IGNORE_PROFILES);
        if (getPreference(context, resource) == REMOTE) {
            // mark it as 'PROFILE_SPECIFIC' config, it has higher priority,
            // will override the none profile specific config.
            // fixed https://github.com/alibaba/spring-cloud-alibaba/issues/2455
            options.add(PROFILE_SPECIFIC);
        }
        return options.toArray(new ConfigData.Option[0]);
    }

    private ConfigPreference getPreference(ConfigDataLoaderContext context,
                                           BoosterNacosConfigDataResource resource) {
        Binder binder = context.getBootstrapContext().get(Binder.class);
        ConfigPreference preference = binder
                .bind("spring.cloud.nacos.config.preference", ConfigPreference.class)
                .orElse(LOCAL);
        String specificPreference = resource.getConfig().getPreference();
        if (specificPreference != null) {
            try {
                preference = ConfigPreference.valueOf(specificPreference.toUpperCase());
            } catch (IllegalArgumentException ignore) {
                // illegal preference value, just ignore.
                log.warn(String.format(
                        "illegal preference value: %s, using default preference: %s",
                        specificPreference, preference));
            }
        }
        return preference;
    }

    private List<PropertySource<?>> pullConfig(ConfigService configService, String group,
                                               String dataId, String suffix, long timeout)
            throws NacosException, IOException {
        String config = configService.getConfig(dataId, group, timeout);
        logLoadInfo(group, dataId, config);
        return NacosDataParserHandler.getInstance().parseNacosData(dataId, config,
                suffix);
    }

    private void logLoadInfo(String group, String dataId, String config) {
        if (config != null) {
            log.info(String.format(
                    "[Nacos Config] Load config[dataId=%s, group=%s] success", dataId,
                    group));
        } else {
            log.warn(String.format("[Nacos Config] config[dataId=%s, group=%s] is empty",
                    dataId, group));
        }
        if (log.isDebugEnabled()) {
            log.debug(String.format(
                    "[Nacos Config] config[dataId=%s, group=%s] content: \n%s", dataId,
                    group, config));
        }
    }

    protected <T> T getBean(ConfigDataLoaderContext context, Class<T> type) {
        if (context.getBootstrapContext().isRegistered(type)) {
            return context.getBootstrapContext().get(type);
        }
        return null;
    }

    private NacosConfigProperties getNacosConfigProperties(final NacosConfigProperties properties, final String namespace) {
        return nacosConfigPropertiesMap.computeIfAbsent(namespace, f -> {
            final var pro = Beans.copyValue(properties, new NacosConfigProperties());
            pro.setNamespace(namespace);
            return pro;
        });
    }

    private ConfigService getConfigService(final NacosConfigProperties properties, final String namespace) {
        return configServiceMap.computeIfAbsent(namespace, f ->
                {
                    try {
                        return NacosFactory.createConfigService(properties.assembleConfigServiceProperties());
                    } catch (NacosException e) {
                        throw new UncheckedException(e);
                    }
                }
        );
    }
}
