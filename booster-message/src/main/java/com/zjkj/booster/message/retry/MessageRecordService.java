package com.zjkj.booster.message.retry;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zjkj.booster.common.exception.SoftInterruptedException;
import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.common.user.UserContentHolder;
import com.zjkj.booster.data.mybatis.base.BasicWithReviserEntity;
import com.zjkj.booster.json.Json;
import com.zjkj.booster.message.config.BoosterMqProperties;
import com.zjkj.booster.message.consumer.MessageHandlers;
import com.zjkj.booster.message.dto.MqMessage;
import com.zjkj.booster.message.dto.MqRecordAddReq;
import com.zjkj.booster.message.dto.MqRetryReq;
import com.zjkj.booster.message.enums.MqStateEnum;
import com.zjkj.booster.message.enums.MqTypeEnum;
import com.zjkj.booster.message.producer.MessageProducer;
import com.zjkj.booster.message.store.MessageRecordRepository;
import com.zjkj.booster.message.store.entity.MessageRecord;
import com.zjkj.booster.sequence.id.IdHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zhongym
 */
@Slf4j
@RequiredArgsConstructor
public class MessageRecordService {
    private final MessageRecordRepository logRepository;
    private final MessageHandlers mqConsumers;
    private final MessageProducer mqProducer;
    private final BoosterMqProperties boosterMqProperties;

    /**
     * 重试mq
     */
    public void retryReq(MqRetryReq req) {
        log.info("=========================>mq重试请求:{}", req);
        List<MessageRecord> records;
        //指定消息某条记录
        if (CollUtil.isNotEmpty(req.getMessageIds())) {
            records = logRepository.listByIds(req.getMessageIds());
        } else {
            records = logRepository.page(new Page<>(1, req.getPageSize(), false), Wrappers.<MessageRecord>lambdaQuery()
                    .eq(Objects.nonNull(req.getType()), MessageRecord::getType, Optional.ofNullable(req.getType()).map(MqTypeEnum::getCode).orElse(null))
                    .eq(MessageRecord::getState, MqStateEnum.FAIL_HANDLE.getCode())
                    .lt(MessageRecord::getRetry, req.getMaxRetry())
                    //只处理最近2天内的，历史的不管了
                    .gt(BasicWithReviserEntity::getRevisedTime, LocalDateTime.now().minusDays(2).with(LocalTime.MIN))
                    .orderByAsc(BasicWithReviserEntity::getRevisedTime)).getRecords();
        }
        if (records.isEmpty()) {
            log.info("-------------------->没有需要重试的mq");
            return;
        }
        log.info("---------------------------->开始重新消费:{}", records.stream().map(MessageRecord::getMessageId).collect(Collectors.toList()));

        records.forEach(record -> {
            log.info("-------------------->重新消费----id={},重试次数:{}", record.getMessageId(), record.getRetry() + 1);
            exec(record);
        });
    }


    /**
     * 插入一条mq日志
     */
    @Transactional(rollbackFor = Exception.class)
    public MessageRecord recordAdd(MqRecordAddReq req) {
        if (MqTypeEnum.CONSUMER.getCode().equals(req.getType())) {
            Assert.hasLength(req.getBizType(), "消费者类型不能为空");
            Assert.hasLength(req.getQueue(), "消费队列不能为空");
        }
        if (MqTypeEnum.PRODUCER.getCode().equals(req.getType())) {
            if (StrUtil.isBlank(req.getBizType())) {
                req.setBizType(MqMessage.PRODUCER);
            }
        }
        return logRepository.saveLog(new MqMessage(
                        IdHelper.getId(),
                        req.getBizType(),
                        req.getExchange(),
                        req.getQueue(),
                        req.getRoutingKey(),
                        Json.serialize(req.getMqContent())),
                MqTypeEnum.fromCode(req.getType()));
    }

    /**
     * 插入一条mq日志、并且马上执行
     */
    public Long andAndExec(MqRecordAddReq req) {
        //保存记录
        MessageRecord record = recordAdd(req);

        //立即执行
        exec(record);

        //从新查询结果
        return record.getMessageId();
    }

    private void exec(MessageRecord record) {
        try {
            UserContentHolder.set(buildUser(record));

            if (MqTypeEnum.CONSUMER.getCode().equals(record.getType())) {
                //消费重试
                this.doBizConsumer(record);
            } else if (MqTypeEnum.PRODUCER.getCode().equals(record.getType())) {
                //发送重试
                this.doProducer(record);
            } else {
                log.info("跳过类型:{}", record.getType());
            }
        } finally {
            UserContentHolder.clean();
        }
    }

    private UserContent buildUser(MessageRecord record) {
        UserContent user = boosterMqProperties.getUser();
        Optional.ofNullable(record.getCreatorId()).ifPresent(user::setCurrentUserId);
        Optional.ofNullable(record.getCreatorName()).ifPresent(user::setCurrentUserName);
        Optional.ofNullable(record.getTenantId()).ifPresent(user::setTenantId);
        Optional.ofNullable(record.getSystemCode()).ifPresent(user::setSystemCode);
        return user;
    }

    private void doProducer(MessageRecord record) {
        try {
            MqMessage req = buildMqMessage(record);
            //发送mq
            mqProducer.sendMessage(req);
            //RabbitTemplateConfig.confirm 确认状态
        } catch (Exception e) {
            log.error("发送mq失败---messageId:{}", record.getMessageId(), e);
            logRepository.updateSate(record.getMessageId(), MqStateEnum.FAIL_HANDLE, e.getMessage());
        }
    }

    private void doBizConsumer(MessageRecord record) {
        // 临时解决多个服务连同一个数据库的情况
        if (!mqConsumers.isExist(record.getBizType())) {
            log.info("业务类型处理器不存在，不执行任何操作:{}--messageId:{}", record.getBizType(), record.getMessageId());
            return;
        }
        try {
            MqMessage req = buildMqMessage(record);

            //消费重试
            mqConsumers.onHandle(req);

            logRepository.updateSate(record.getMessageId(), MqStateEnum.SUCC_HANDLE, null);
            log.info("成功消费-{}----messageId={}", record.getBizType(), record.getMessageId());
        } catch (SoftInterruptedException e) {
            logRepository.updateSate(record.getMessageId(), MqStateEnum.SUCC_HANDLE, e.getMessage());
            log.info("放弃消费-{}----messageId={}", record.getBizType(), record.getMessageId(), e);
        } catch (Exception e) {
            logRepository.updateSate(record.getMessageId(), MqStateEnum.FAIL_HANDLE, e.getMessage());
            log.info("失败消费-{}----messageId={}", record.getBizType(), record.getMessageId(), e);
        }
    }

    private MqMessage buildMqMessage(MessageRecord record) {
        return new MqMessage()
                .setMessageId(record.getMessageId())
                .setMd5(record.getMd5())
                .setBizType(record.getBizType())
                .setExchange(record.getExchange())
                .setQueue(record.getQueue())
                .setRoutingKey(record.getRoutingKey())
                .setMqContent(record.getMqContent());
    }

}
