package com.zjkj.booster.data.mybatis.config;

import com.zjkj.booster.core.provider.OwnerIdProvider;
import com.zjkj.booster.data.mybatis.permission.*;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureOrder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

/**
 * @author zhongym
 */
@AutoConfiguration
@AutoConfigureOrder(Ordered.LOWEST_PRECEDENCE)
@ConditionalOnBean(OwnerIdProvider.class)
@ConditionalOnProperty(prefix = BoosterDataPermissionProperties.PREFIX, name = "enabled", havingValue = "true", matchIfMissing = false)
@EnableConfigurationProperties({BoosterDataPermissionProperties.class})
public class BoosterDataPermissionAutoConfiguration {

    @Bean
    public DataPermissionAdvisor dataPermissionAdvisor() {
        return new DataPermissionAdvisor();
    }

    @Bean
    @ConditionalOnMissingBean
    public BoosterDataPermissionHandler boosterDataPermissionHandler(
            OwnerIdProvider ownerIdProvider,
            BoosterDataPermissionProperties properties) {
        return new BoosterDataPermissionHandlerImpl(ownerIdProvider, properties);
    }

    @Bean
    @Order(value = 30000)
    @ConditionalOnMissingBean
    public BoosterDataPermissionInterceptor dataPermissionInterceptor(
            BoosterDataPermissionHandler dataPermissionHandler) {
        return new BoosterDataPermissionInterceptor(dataPermissionHandler);
    }


}
