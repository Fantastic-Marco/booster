package com.zjkj.booster.config.nacos;

import com.alibaba.cloud.nacos.NacosConfigProperties;
import org.apache.commons.logging.Log;
import org.springframework.boot.context.config.ConfigDataResource;
import org.springframework.boot.context.config.Profiles;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/24 上午11:14
 */
public class BoosterNacosConfigDataResource extends ConfigDataResource {
    private final NacosConfigProperties properties;

    private final boolean optional;

    private final Profiles profiles;

    private final Log log;

    private final BoosterNacosItemConfig config;

    public BoosterNacosConfigDataResource(NacosConfigProperties properties, boolean optional,
                                   Profiles profiles, Log log, BoosterNacosItemConfig config) {
        this.properties = properties;
        this.optional = optional;
        this.profiles = profiles;
        this.log = log;
        this.config = config;
    }

    public NacosConfigProperties getProperties() {
        return this.properties;
    }

    public boolean isOptional() {
        return this.optional;
    }

    public String getProfiles() {
        return StringUtils.collectionToCommaDelimitedString(getAcceptedProfiles());
    }

    List<String> getAcceptedProfiles() {
        return this.profiles.getAccepted();
    }

    public Log getLog() {
        return this.log;
    }

    public BoosterNacosItemConfig getConfig() {
        return config;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BoosterNacosConfigDataResource that = (BoosterNacosConfigDataResource) o;
        return optional == that.optional && Objects.equals(properties, that.properties)
                && Objects.equals(profiles, that.profiles)
                && Objects.equals(log, that.log) && Objects.equals(config, that.config);
    }

    @Override
    public int hashCode() {
        return Objects.hash(properties, optional, profiles, log, config);
    }

    @Override
    public String toString() {
        return "BoosterNacosConfigDataResource{" + "properties=" + properties + ", optional="
                + optional + ", profiles=" + profiles + ", config=" + config + '}';
    }

}
