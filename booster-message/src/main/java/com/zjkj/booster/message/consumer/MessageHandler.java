package com.zjkj.booster.message.consumer;


import com.zjkj.booster.message.dto.MqMessage;

/**
 * @author zhongym
 */
public interface MessageHandler {

    /**
     * 业务处理
     *
     * @param message mq
     */
    void onHandle(MqMessage message);

    /**
     * 业务类型
     *
     * @return 业务类型
     */
    String getBizType();

}
