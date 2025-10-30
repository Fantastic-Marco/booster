package com.zjkj.booster.message.config;

import com.zjkj.booster.message.consumer.MessageHandler;
import com.zjkj.booster.message.consumer.MessageHandlers;
import com.zjkj.booster.message.producer.MessageProducerImpl;
import com.zjkj.booster.message.retry.MessageRecordJobController;
import com.zjkj.booster.message.retry.MessageRecordService;
import com.zjkj.booster.message.store.MessageRecordMapper;
import com.zjkj.booster.message.store.MessageRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collection;

/**
 * @author zhongym
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(BoosterMqProperties.class)
@MapperScan(basePackageClasses = MessageRecordMapper.class)
public class BoosterMqAutoConfiguration {

    @Bean
    public RabbitTemplateConfig templateConfig(RabbitTemplate rabbitTemplate,
                                               MessageRecordRepository messageRecordRepository) {
        return new RabbitTemplateConfig(rabbitTemplate, messageRecordRepository);
    }

    @Bean
    public MessageRecordRepository messageRecordRepository() {
        return new MessageRecordRepository();
    }

    @Bean
    public MessageProducerImpl messageProducer(RabbitTemplate rabbitTemplate,
                                               MessageRecordRepository messageRecordRepository,
                                               BoosterMqProperties boosterMqProperties) {
        return new MessageProducerImpl(rabbitTemplate, messageRecordRepository, boosterMqProperties);
    }

    @Bean
    public MessageHandlers messageHandlers(Collection<MessageHandler> handlers) {
        return new MessageHandlers(handlers);
    }

    @Bean
    public MessageRecordService messageRecordService(MessageRecordRepository messageRecordRepository,
                                                     MessageHandlers mqConsumers,
                                                     MessageProducerImpl mqProducer,
                                                     BoosterMqProperties boosterMqProperties) {
        return new MessageRecordService(messageRecordRepository, mqConsumers, mqProducer, boosterMqProperties);
    }

    @Bean
    @ConditionalOnWebApplication
    @ConditionalOnMissingBean
    public MessageRecordJobController messageRecordJobController(MessageRecordService messageRecordService) {
        return new MessageRecordJobController(messageRecordService);
    }

}
