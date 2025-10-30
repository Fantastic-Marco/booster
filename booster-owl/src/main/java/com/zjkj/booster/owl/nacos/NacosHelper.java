package com.zjkj.booster.owl.nacos;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.alibaba.cloud.nacos.NacosServiceManager;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.listener.EventListener;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.zjkj.booster.common.exception.Exceptions;

import java.util.List;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/6/2 上午10:04
 */
public class NacosHelper {
    private final NamingService namingService;
    // 分组
    private final String group;

    private final NacosServiceManager nacosServiceManager;

    public NacosHelper(final NacosServiceManager nacosServiceManager, final NacosDiscoveryProperties discoveryProperties) {
        this.nacosServiceManager = nacosServiceManager;
        this.group = discoveryProperties.getGroup();
        this.namingService = this.createNamingService();
    }

    public List<Instance> getAllAvailableInstances(final String serviceName) {
        try {
            return this.namingService.selectInstances(serviceName, this.group, Boolean.TRUE);
        } catch (NacosException e) {
            throw Exceptions.unchecked(e);
        }
    }

    public void subscribe(final String serviceName, final EventListener listener) {
        try {
            this.namingService.subscribe(serviceName, this.group, listener);
        } catch (NacosException e) {
            throw Exceptions.unchecked(e);
        }
    }

    private NamingService createNamingService() {
        return this.nacosServiceManager.getNamingService();
    }
}
