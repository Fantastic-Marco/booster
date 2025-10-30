package com.zjkj.booster.message.store;

import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.common.user.UserContentHolder;
import com.zjkj.booster.data.mybatis.base.BaseRepository;
import com.zjkj.booster.message.enums.MqStateEnum;
import com.zjkj.booster.message.dto.MqMessage;
import com.zjkj.booster.message.enums.MqTypeEnum;
import com.zjkj.booster.message.store.entity.MessageRecord;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * mq消息日志服务仓库类
 *
 * @author zhongym
 * @since 2021-05-24 14:14:10
 */
@Slf4j
public class MessageRecordRepository extends BaseRepository<MessageRecordMapper, MessageRecord> {

    public void updateSate(Long messageId, MqStateEnum state, String remark) {
        log.info("更新消息状态-{}----messageId={}", state.getDesc(), messageId);
        MessageRecord record = new MessageRecord()
                .setMessageId(messageId)
                .setFinishTime(MqStateEnum.SUCC_HANDLE.equals(state) ? LocalDateTime.now() : null)
                .setState(state.getCode())
                .setRemark(remark != null && remark.length() > 2000 ? remark.substring(0, 2000) : remark);
        record.setRevisedTime(LocalDateTime.now());
        baseMapper.updateSate(record);
    }

    public MessageRecord saveLog(MqMessage event, MqTypeEnum typeEnum) {
        log.info("保存消息日志----messageId={}", event.getMessageId());
        UserContent userContent = UserContentHolder.get();
        MessageRecord entity = new MessageRecord()
                .setMessageId(event.getMessageId())
                .setMd5(event.getMd5())
                .setType(typeEnum.getCode())
                .setBizType(event.getBizType())
                .setExchange(event.getExchange())
                .setRoutingKey(event.getRoutingKey())
                .setQueue(event.getQueue())
                .setMqContent(Optional.ofNullable(event.getMqContent()).orElse(""))
                .setRetry(-1)
                .setState(MqStateEnum.WAIT_HANDLE.getCode())
                .setTenantId(Optional.ofNullable(userContent).map(UserContent::getTenantId).orElse(null))
                .setSystemCode(Optional.ofNullable(userContent).map(UserContent::getSystemCode).orElse(null));
        this.save(entity);
        return entity;
    }

}