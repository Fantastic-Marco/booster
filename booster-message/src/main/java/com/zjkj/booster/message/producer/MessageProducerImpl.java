package com.zjkj.booster.message.producer;


import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.common.user.UserContentHolder;
import com.zjkj.booster.message.config.BoosterMqProperties;
import com.zjkj.booster.message.dto.MqMessage;
import com.zjkj.booster.message.enums.MqStateEnum;
import com.zjkj.booster.message.enums.MqTypeEnum;
import com.zjkj.booster.message.store.MessageRecordRepository;
import com.zjkj.booster.message.store.entity.MessageRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * rabbitmq生产者
 *
 * @author zhongym
 * @since 2021-01-16 16:21
 */
@Slf4j
@RequiredArgsConstructor
public class MessageProducerImpl implements MessageProducer {
    private final RabbitTemplate rabbitTemplate;
    private final MessageRecordRepository recordRepository;
    private final BoosterMqProperties boosterMqProperties;

    @Override
    public void sendOnAfterCommit(MqMessage req) {
        //业务事务内保存日志
        recordRepository.saveLog(req, MqTypeEnum.PRODUCER);
        //事务提交后发送
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                doSendAndConfirm(req);
            }
        });
    }

    @Override
    public void sendOnNow(MqMessage req) {
        //保存日志
        recordRepository.saveLog(req, MqTypeEnum.PRODUCER);
        //立即发送
        this.doSendAndUpdateState(req);
    }


    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void sendOnNewTransaction(MqMessage req) {
        //保存日志
        recordRepository.saveLog(req, MqTypeEnum.PRODUCER);
        //立即发送
        this.doSendAndUpdateState(req);
    }

    @Override
    public void sendMessage(MqMessage req) {
        log.info("sendMq--messageId:{}", req.getMessageId());

        if(Objects.nonNull(req.getDelay()) && req.getDelay()>0){
            this.sendDelayMessage(req.getMessageId().toString(),
                    req.getExchange(),
                    req.getRoutingKey(),
                    req.getMqContent(),
                    req.getDelay());
            return;
        }

        // 立即发送mq
        this.sendMessage(req.getMessageId().toString(),
                req.getExchange(),
                req.getRoutingKey(),
                req.getMqContent());
    }

    /**
     * 发送mq, 交由confirm机制回调后再更新状态
     */
    private void doSendAndConfirm(MqMessage req) {
        try {
            //发送mq
            this.sendMessage(req);
            //RabbitTemplateConfig.confirm 确认状态
        } catch (Exception e) {
            log.error("发送mq失败,messageId:{}", req.getMessageId(), e);
            recordRepository.updateSate(req.getMessageId(), MqStateEnum.FAIL_HANDLE, e.getMessage());
        }
    }

    /**
     * 发送后mq, 立即更新日志状态
     */
    private void doSendAndUpdateState(MqMessage req) {
        try {
            //发送mq
            this.sendMessage(req);
            //RabbitTemplateConfig.confirm回调时可能事务都没提交，只能在这里更新日志状态
            recordRepository.updateSate(req.getMessageId(), MqStateEnum.SUCC_HANDLE, null);
        } catch (Exception e) {
            log.error("发送mq失败,messageId:{}", req.getMessageId(), e);
            recordRepository.updateSate(req.getMessageId(), MqStateEnum.FAIL_HANDLE, e.getMessage());
        }
    }

    /**
     * 发送消息
     *
     * @param exchange  交换机名称
     * @param routerKey 路由key
     * @param json      消息内容
     */
    public void sendMessage(String msgId, String exchange, String routerKey, String json) {
        log.info("发送MQ消息exchange:{},routerKey:{},body:{}", exchange, routerKey, json);
        UserContent userContent = Optional.ofNullable((UserContent) UserContentHolder.get())
                .orElse(boosterMqProperties.getUser());
        rabbitTemplate.convertAndSend(exchange, routerKey, json,
                (message) -> {
                    message.getMessageProperties().setHeader("operatorId", userContent.getCurrentUserId());
                    message.getMessageProperties().setHeader("operatorName", userContent.getCurrentUserName());
                    message.getMessageProperties().setHeader("tenantId", userContent.getTenantId());
                    message.getMessageProperties().setHeader("systemCode", userContent.getSystemCode());
                    message.getMessageProperties().setHeader("operateTime", LocalDateTime.now());
                    message.getMessageProperties().setMessageId(msgId);
                    message.getMessageProperties().setContentEncoding("UTF-8");
                    message.getMessageProperties().setContentType(MessageProperties.CONTENT_TYPE_JSON);
                    return message;
                }
                , new CorrelationData(msgId));
    }

    /**
     * 发送消息延迟队列
     *
     * @param exchange  交换机名称
     * @param routerKey 路由key
     * @param json      消息内容
     */
    public void sendDelayMessage(String msgId, String exchange, String routerKey, String json,Integer delay) {
        log.info("发送MQ消息exchange:{},routerKey:{},body:{}", exchange, routerKey, json);
        UserContent userContent = Optional.ofNullable((UserContent) UserContentHolder.get())
                .orElse(boosterMqProperties.getUser());
        rabbitTemplate.convertAndSend(exchange, routerKey, json,
                (message) -> {
                    message.getMessageProperties().setHeader("operatorId", userContent.getCurrentUserId());
                    message.getMessageProperties().setHeader("operatorName", userContent.getCurrentUserName());
                    message.getMessageProperties().setHeader("tenantId", userContent.getTenantId());
                    message.getMessageProperties().setHeader("systemCode", userContent.getSystemCode());
                    message.getMessageProperties().setHeader("operateTime", LocalDateTime.now());
                    message.getMessageProperties().setMessageId(msgId);
                    message.getMessageProperties().setContentEncoding("UTF-8");
                    message.getMessageProperties().setContentType(MessageProperties.CONTENT_TYPE_JSON);
                    message.getMessageProperties().setDelay(delay);
                    return message;
                }
                , new CorrelationData(msgId));
    }
}
