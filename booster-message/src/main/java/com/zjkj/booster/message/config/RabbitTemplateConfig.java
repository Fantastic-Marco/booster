package com.zjkj.booster.message.config;

import com.zjkj.booster.message.enums.MqStateEnum;
import com.zjkj.booster.message.store.MessageRecordRepository;
import com.zjkj.booster.message.store.entity.MessageRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import javax.annotation.PostConstruct;

/**
 * @author zhongym
 */
@Slf4j
@RequiredArgsConstructor
public class RabbitTemplateConfig implements RabbitTemplate.ConfirmCallback, RabbitTemplate.ReturnsCallback {
    private final RabbitTemplate rabbitTemplate;
    private final MessageRecordRepository messageRecordRepository;

    @PostConstruct
    public void init() {
        rabbitTemplate.setConfirmCallback(this);
        rabbitTemplate.setReturnsCallback(this);
    }

    @Override
    public void confirm(CorrelationData correlationData, boolean ack, String cause) {
        if (correlationData == null || correlationData.getId() == null) {
            log.info("correlationData为空,ack结果:{},cause:{},消息唯一标识:{}", ack, cause, correlationData);
            return;
        }
        Long messageId = Long.valueOf(correlationData.getId());
        log.info("消息发送到Exchange{}--messageId:{}", ack ? "成功" : "失败", messageId);

        MessageRecord messageRecord = messageRecordRepository.getById(messageId);
        if (messageRecord == null) {
            log.info("messageRecord为空,ack结果:{},cause:{},消息唯一标识:{}", ack, cause, correlationData);
            return;
        }
        //更新状态
        messageRecordRepository.updateSate(messageRecord.getMessageId(), ack ? MqStateEnum.SUCC_HANDLE : MqStateEnum.FAIL_HANDLE, cause);
    }

    @Override
    public void returnedMessage(ReturnedMessage returned) {
        log.info("消息主体 message:{},交换器exchange:{},routing:{},replyText:{}",
                returned.getMessage(), returned.getExchange(), returned.getRoutingKey(), returned.getReplyText());
    }


}
