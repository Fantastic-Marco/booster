package com.zjkj.booster.message.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Map;

/**
 * @author zhongym
 */
@Data
@Accessors(chain = true)
public class MqRecordAddReq implements Serializable {
    /**
     * 类型  1：生产者，2：消息者
     */
    private Integer type;

    /**
     * 消费者类型
     */
    private String bizType;

    /**
     * 交换机
     */
    private String exchange;

    /**
     * 队列
     */
    private String queue;

    /**
     * 路由key
     */
    private String routingKey;

    /**
     * 消息内容json
     */
    private Map<String, Object> mqContent;

    /**
     * 创建人id (不传默认0)
     */
    private Long creatorId = 0L;

    /**
     * 创建人名称(不传默认系统)
     */
    private String creatorName = "系统";

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 系统编码
     */
    private String systemCode;
}
