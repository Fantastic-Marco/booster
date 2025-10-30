package com.zjkj.booster.message.consumer;

import cn.hutool.core.util.NumberUtil;
import com.rabbitmq.client.Channel;
import com.zjkj.booster.common.exception.SoftInterruptedException;
import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.common.user.UserContentHolder;
import com.zjkj.booster.message.config.BoosterMqProperties;
import com.zjkj.booster.message.dto.MqMessage;
import com.zjkj.booster.message.enums.MqStateEnum;
import com.zjkj.booster.message.enums.MqTypeEnum;
import com.zjkj.booster.message.store.MessageRecordRepository;
import com.zjkj.booster.message.store.entity.MessageRecord;
import com.zjkj.booster.sequence.id.IdHelper;
import com.zjkj.booster.util.spring.context.SpringContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Optional;

/**
 * 1、RabbitListener加在方法上：
 *
 * <pre>{@code
 * @Slf4j
 * @Component
 * @RequiredArgsConstructor
 * public class DemoListener extends BaseMessageHandler {
 *
 *     @RabbitListener(bindings = @QueueBinding(
 *             exchange = @Exchange(name = DataViewMqConstants.DEMO_EXCHANGE),
 *             value = @Queue(DataViewMqConstants.Queue.DEMO_QUEUE),
 *             key = DataViewMqConstants.DEMO_EXCHANGE
 *     ))
 *     @Override
 *     public void listener(Message message, Channel channel) {
 *         super.listener(message, channel);
 *     }
 *
 *     @Override
 *     public void onHandle(MqMessage mq) {
 *         log.info("接收到信息变更 === CreateCustomerReq ==={}", mq.getMqContent());
 *     }
 *
 *     @Override
 *     public String getBizType() {
 *         return "DEMO";
 *     }
 * }
 * }</pre>
 * <p>
 * 2、RabbitListener加在类上：
 *
 * <pre>{@code
 * @Slf4j
 * @Component
 * @RequiredArgsConstructor
 * @RabbitListener(bindings = @QueueBinding(
 *         exchange = @Exchange(name = DataViewMqConstants.DEMO_EXCHANGE),
 *         value = @Queue(DataViewMqConstants.Queue.DEMO_QUEUE),
 *         key = DataViewMqConstants.DEMO_EXCHANGE
 * ))
 * public class DemoListener extends BaseMessageHandler {
 *
 *     @Override
 *     public void onHandle(MqMessage mq) {
 *         log.info("接收到信息变更 === CreateCustomerReq ==={}", mq.getMqContent());
 *     }
 *
 *     @Override
 *     public String getBizType() {
 *         return "DEMO";
 *     }
 * }
 * }</pre>
 *
 * @author zhongym
 */
@Slf4j
public abstract class BaseMessageHandler implements MessageHandler {
    @Resource
    private MessageRecordRepository recordRepository;
    @Resource
    protected BoosterMqProperties boosterMqProperties;


    @RabbitHandler
    public final void listener(byte[] body, Message message, Channel channel) {
        this.listener(message, channel);
    }

    @RabbitHandler
    public final void listener(String body, Message message, Channel channel) {
        this.listener(message, channel);
    }

    /**
     * mq事件回调方法
     */
    public void listener(Message message, Channel channel) {
        log.info("==============接收mq消息-[bizType={} body={}]", getBizType(), new String(message.getBody()));
        //设置用户信息
        UserContentHolder.set(parseUser(message));

        //构建消息体
        MqMessage mq = buildMessage(message);

        //保存日志
        recordRepository.saveLog(mq, MqTypeEnum.CONSUMER);
        try {
            log.info("开始消费-{}----messageId={}", mq.getBizType(), mq.getMessageId());

            //回调子类实现
            SpringContextHolder.getBean(getClass()).onHandle(mq);

            recordRepository.updateSate(mq.getMessageId(), MqStateEnum.SUCC_HANDLE, null);
            log.info("成功消费-{}----messageId={}", mq.getBizType(), mq.getMessageId());
        } catch (SoftInterruptedException e) {
            recordRepository.updateSate(mq.getMessageId(), MqStateEnum.SUCC_HANDLE, e.getMessage());
            log.info("放弃消费-{}----messageId={}", mq.getBizType(), mq.getMessageId(), e);
        } catch (Exception e) {
            recordRepository.updateSate(mq.getMessageId(), MqStateEnum.FAIL_HANDLE, e.getMessage());
            log.info("失败消费-{}----messageId={}", mq.getBizType(), mq.getMessageId(), e);
        } finally {
            try {
                long tag = message.getMessageProperties().getDeliveryTag();
                channel.basicAck(tag, false);
            } catch (IOException ex) {
                log.error("basicAck error", ex);
            }
            UserContentHolder.clean();
        }
    }

    protected MqMessage buildMessage(Message message) {
        return new MqMessage(
                IdHelper.getId(),
                getBizType(),
                message.getMessageProperties().getReceivedExchange(),
                message.getMessageProperties().getConsumerQueue(),
                message.getMessageProperties().getReceivedRoutingKey(),
                new String(message.getBody()));
    }

    protected UserContent parseUser(Message message) {
        MessageProperties messageProperties = message.getMessageProperties();
        Long operatorId = messageProperties.getHeader("operatorId");
        String operatorName = messageProperties.getHeader("operatorName");
        Long tenantId = messageProperties.getHeader("tenantId");
        String systemCode = messageProperties.getHeader("systemCode");

        UserContent userContent = boosterMqProperties.getUser();
        if (operatorId != null && operatorName != null) {
            userContent.setCurrentUserId(operatorId);
            userContent.setCurrentUserName(operatorName);
        }
        Optional.ofNullable(tenantId).ifPresent(userContent::setTenantId);
        Optional.ofNullable(systemCode).ifPresent(userContent::setSystemCode);
        return userContent;
    }
}
