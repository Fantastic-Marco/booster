package com.zjkj.booster.message.consumer;

import com.zjkj.booster.common.exception.BusinessException;
import com.zjkj.booster.message.dto.MqMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.Assert;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author zhongym
 */
@Slf4j
public class MessageHandlers {
    private final Map<String, MessageHandler> handlerMap = new ConcurrentHashMap<>();

    public MessageHandlers(Collection<MessageHandler> handlers) {
        handlers.forEach(handler -> {
            if (handlerMap.containsKey(handler.getBizType())) {
                throw new BusinessException("重复的消费类型:" + handler.getBizType());
            }
            handlerMap.putIfAbsent(handler.getBizType(), handler);
        });
    }

    /**
     * 业务处理
     *
     * @param req mq
     */
    public void onHandle(MqMessage req) {
        MessageHandler consumer = handlerMap.get(req.getBizType());
        if (consumer == null) {
            log.warn("未知的业务类型:{}", req.getBizType());
            return;
        }
        consumer.onHandle(req);
    }

    /**
     * 是否存在对应的处理器
     *
     * @param bizType
     * @return
     */
    public boolean isExist(String bizType) {
        return handlerMap.containsKey(bizType);
    }
}
