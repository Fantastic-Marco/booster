package com.zjkj.booster.messaging.config;

import com.zjkj.booster.messaging.consumer.ConsumerHandler;
import com.zjkj.booster.messaging.context.BoosterMessagingListenerContext;
import com.zjkj.booster.messaging.datacarrier.BoosterMessageProducer;
import com.zjkj.booster.messaging.producer.BoosterMessagingClient;
import com.zjkj.booster.messaging.producer.BoosterProducerServiceImpl;
import com.zjkj.booster.messaging.producer.ProducerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.openfeign.FeignClientFactoryBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午4:21
 */
@Slf4j
@AutoConfiguration
@ConditionalOnProperty(value = "booster.messaging.enabled", havingValue = "true", matchIfMissing = true)
public class BoosterMessagingAutoConfiguration {
    @ConfigurationProperties(prefix = "booster.messaging")
    @Bean
    public BoosterMessagingProperties boosterMessagingProperties() {
        return new BoosterMessagingProperties();
    }

    @Bean
    public BoosterMessagingListenerContext boosterMessagingListenerContext() {
        return new BoosterMessagingListenerContext();
    }

    @Bean
    public BoosterMessagingClient boosterRabbitClient(final BeanFactory beanFactory, final Environment environment) {
        final var factoryBean = new FeignClientFactoryBean();
        factoryBean.setContextId(BoosterMessagingClient.CONTEXT_ID);
        factoryBean.setName(BoosterMessagingClient.NAME);
        factoryBean.setPath(BoosterMessagingClient.PATH);
        factoryBean.setType(BoosterMessagingClient.class);
        factoryBean.setBeanFactory(beanFactory);
        factoryBean.setRefreshableClient(environment.getProperty("feign.client.refresh-enabled", Boolean.class, Boolean.FALSE));
        return (BoosterMessagingClient)factoryBean.getObject();
    }

    @Bean
    public ProducerService boosterProducerService(final BoosterMessagingClient boosterMessagingClient) {
        return new BoosterProducerServiceImpl(boosterMessagingClient);
    }

    @Bean
    public ConsumerHandler consumerHandler(final BoosterMessageProducer boosterMessageProducer) {
        return new ConsumerHandler(boosterMessageProducer);
    }

    @Bean
    BoosterMessagingDisruptorFactory boosterMessagingDisruptorFactory(final BoosterMessagingListenerContext boosterMessagingListenerContext) {
        return new BoosterMessagingDisruptorFactory(boosterMessagingListenerContext);
    }

    @Bean
    BoosterMessageProducer boosterMessageProducer(final BoosterMessagingDisruptorFactory boosterMessagingDisruptorFactory) {
        return boosterMessagingDisruptorFactory.producer();
    }
}
