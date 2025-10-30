package com.zjkj.booster.canal.config;

import com.zjkj.booster.canal.context.CanalListenerContext;
import com.zjkj.booster.canal.handler.*;
import com.zjkj.booster.canal.rabbit.CanalMessageDeclare;
import com.zjkj.booster.canal.rabbit.CanalMessageListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.MessageListenerContainer;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@ConditionalOnClass({RabbitTemplate.class, AmqpAdmin.class})
@ConditionalOnProperty(value = "canal.rabbitmq.enabled", havingValue = "true")
public class CanalAutoConfiguration {

    @Bean
    public MessageListenerContainer messageListenerContainer(final CachingConnectionFactory connectionFactory,
                                                             final CanalListenerContext canalListenerContext,
                                                             final AmqpAdmin amqpAdmin,
                                                             final CanalRabbitProperties properties) {
        log.info("****************************canal消息{}监听器启动 ***************************************", properties.getQueues());
        final var container = new SimpleMessageListenerContainer(connectionFactory);
        if (properties.getEnableAsync()) {
            container.setConcurrentConsumers(properties.getConcurrentConsumers());
            container.setMaxConcurrentConsumers(properties.getMaxConcurrentConsumers());
        }
        container.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        final var declare = new CanalMessageDeclare(amqpAdmin, properties, container);
        declare.declareAndBinding();
        container.setMessageListener(new CanalMessageListener(canalListenerContext));
        return container;
    }

    @Bean
    public CanalListenerContext canalListenerContext(final ApplicationContext applicationContext,
                                                     final CanalConsumeFailHandler canalConsumeFailHandler,
                                                     final CanalMsgLogHandler canalMsgLogHandler) {
        return new CanalListenerContext(applicationContext, canalConsumeFailHandler, canalMsgLogHandler);
    }

    @Bean
    @ConfigurationProperties("canal.rabbitmq")
    public CanalRabbitProperties canalRabbitProperties() {
        return new CanalRabbitProperties();
    }

    @Bean
    @ConditionalOnMissingBean(value = CanalConsumeFailHandler.class)
    public CanalConsumeFailHandler canalConsumeFailHandler() {
        return new DefaultCanalConsumeFailHandler();
    }

    @Bean
    @ConditionalOnMissingBean(value = CanalMsgLogHandler.class)
    public CanalMsgLogHandler CanalMsgLogHandler() {
        return new DefaultCanalMsgLogHandler();
    }
}
