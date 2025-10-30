package com.zjkj.booster.feign.config;

import com.zjkj.booster.feign.interceptor.BoosterInnerFeignInterceptor;
import com.zjkj.booster.feign.interceptor.BoosterTenantFeignInterceptor;
import com.zjkj.booster.feign.interceptor.BoosterUserFeignInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/22 上午11:11
 */
@AutoConfiguration
@ConditionalOnClass(name = {"feign.Feign"})
public class BoosterFeignAutoConfiguration {

    @Bean
    @Order(value = 1000)
    @ConditionalOnMissingBean
    public BoosterUserFeignInterceptor boosterUserInterceptor() {
        return new BoosterUserFeignInterceptor();
    }

    @Bean
    @Order(value = 2000)
    @ConditionalOnMissingBean
    public BoosterTenantFeignInterceptor boosterTenantFeignInterceptor() {
        return new BoosterTenantFeignInterceptor();
    }

    @Bean
    @Order(value = 3000)
    @ConditionalOnMissingBean
    public BoosterInnerFeignInterceptor boosterInnerFeignInterceptor() {
        return new BoosterInnerFeignInterceptor();
    }
}
