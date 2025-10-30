package com.zjkj.booster.canal.util;

import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;

public class RabbitMqReply {


    private RabbitMqReply() {
    }

    /**
     * 正常消费答应
     *
     * @param message Message
     * @param channel Channel
     */
    public static void ack(Message message, Channel channel) {
        try {
            if (channel.isOpen()){
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 拒绝并且重回队列
     *
     * @param message Message
     * @param channel Channel
     */
    public static void requeue(Message message, Channel channel) {
        try {
            if (channel.isOpen()) {
                channel.basicReject(message.getMessageProperties().getDeliveryTag(), true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 拒绝并且丢弃消息
     *
     * @param message Message
     * @param channel Channel
     */
    public static void reject(Message message, Channel channel) {
        try {
            if (channel.isOpen()) {
                channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
