package com.zjkj.booster.config.nacos;

import com.alibaba.cloud.nacos.configdata.NacosConfigDataResource;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/24 上午11:05
 */

public class BoosterNacosItemConfig extends NacosConfigDataResource.NacosItemConfig {
    public BoosterNacosItemConfig() {
    }

    public BoosterNacosItemConfig(String namespace) {
        this.namespace = namespace;
    }

    public BoosterNacosItemConfig(String group, String dataId, String suffix, boolean refreshEnabled, String preference) {
        super(group, dataId, suffix, refreshEnabled, preference);
    }

    public BoosterNacosItemConfig(String group, String dataId, String suffix, boolean refreshEnabled, String preference, String namespace) {
        super(group, dataId, suffix, refreshEnabled, preference);
        this.namespace = namespace;
    }

    private String namespace;

    public String getNamespace() {
        return namespace;
    }

    public BoosterNacosItemConfig setNamespace(String namespace) {
        this.namespace = namespace;
        return this;
    }
}
