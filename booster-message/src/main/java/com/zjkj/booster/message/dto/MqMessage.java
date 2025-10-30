package com.zjkj.booster.message.dto;

import cn.hutool.crypto.digest.MD5;
import com.zjkj.booster.json.Json;
import com.zjkj.booster.sequence.id.IdHelper;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @author zhongym
 */
@Data
@Accessors(chain = true)
public class MqMessage {
    public static final String PRODUCER = "producer";

    /**
     * 消息id
     */
    private Long messageId;
    /**
     * 消息md5值
     */
    private String md5;
    /**
     * 业务类型
     */
    private String bizType;
    /**
     * 交换机
     */
    private String exchange;
    /**
     * 消费队列
     */
    private String queue;
    /**
     * 路由key
     */
    private String routingKey;
    /**
     * 消息内容json
     */
    private String mqContent;

    /**
     * 发送延迟时间，大于0 存在延迟发送，否则为0及时推送
     */
    private Integer delay;

    public MqMessage() {
    }

    /**
     * 构建message
     */
    public MqMessage(Long messageId,
                     String bizType,
                     String exchange,
                     String queue,
                     String routingKey,
                     String mqContent) {
        this.setMessageId(messageId);
        this.setMd5(MD5.create().digestHex(mqContent));
        this.setBizType(bizType);
        this.setExchange(exchange);
        this.setQueue(queue);
        this.setRoutingKey(routingKey);
        this.setMqContent(mqContent);
    }


    /**
     * 构建message
     */
    public MqMessage(Long messageId,
                     String bizType,
                     String exchange,
                     String queue,
                     String routingKey,
                     String mqContent,
                     Integer  delay) {
        this.setMessageId(messageId);
        this.setMd5(MD5.create().digestHex(mqContent));
        this.setBizType(bizType);
        this.setExchange(exchange);
        this.setQueue(queue);
        this.setRoutingKey(routingKey);
        this.setMqContent(mqContent);
        this.setDelay(delay);
    }

    /**
     * 构建发送message
     *
     * @param bizType    业务类型
     * @param exchange   交换器
     * @param routingKey 路由key
     * @param mqContent  json
     * @return 请求
     */
    public static MqMessage build(String bizType, String exchange, String routingKey, String mqContent) {
        return new MqMessage(IdHelper.getId(), bizType,
                exchange, "", routingKey, mqContent);
    }

    /**
     * 构建发送message
     *
     * @param bizType    业务类型
     * @param exchange   交换器
     * @param routingKey 路由key
     * @param mqContent  json
     * @param delay       延迟时间
     * @return 请求
     */
    public static MqMessage build(String bizType, String exchange, String routingKey, String mqContent,Integer  delay) {
        return new MqMessage(IdHelper.getId(), bizType,
                exchange, "", routingKey, mqContent, delay);
    }

    /**
     * 构建发送message
     *
     * @param exchange   交换器
     * @param routingKey 路由key
     * @param mqContent  json
     * @return 请求
     */
    public static MqMessage build(String exchange, String routingKey, String mqContent) {
        return build(PRODUCER, exchange, routingKey, mqContent);
    }


    /**
     * 构建发送message
     *
     * @param exchange  交换器
     * @param mqContent json
     * @return 请求
     */
    public static MqMessage build(String exchange, String mqContent) {
        return build(exchange, "", mqContent);
    }


}
