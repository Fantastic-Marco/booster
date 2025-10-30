package com.zjkj.booster.messaging.dto;

import com.zjkj.booster.messaging.domain.TransactionEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:16
 */
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
@Accessors(chain = true)
@Data
public class SendMessage implements Serializable {

    private static final long serialVersionUID = 2029161744307060273L;
    /**
     * 消息ID
     */
    private Long messageId;
    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 消息类型
     */
    private String messageType;
    /**
     * 消息体
     */
    private String messageBody;

    /**
     * 消息发送方
     */
    private String requester;
    /**
     * 消息消费方(指业务消费方)
     */
    private String responder;
    /**
     * 消息锁定KEY,用于作幂等,如果不需要,该KEY为空
     */
    private String lockKey;
    /**
     * 索引,用于业务方快速检索消息
     */
    private String indexInfo;
    /**
     * 重试次数
     */
    private Integer tryCount;

    /**
     * 配置编码
     */
    private String configCode;

    /**
     * 路由key （为了支持动态路由key）
     */
    private String routingKey;

    /**
     * 事务类型
     * <pre>
     *     默认事务提交之后发送消息
     * </pre>
     */
    private TransactionEnum transaction;
    /**
     * 消息头
     */
    private final Map<String, Object> headers = new HashMap<>();
    /**
     * 额外的参数
     */
    private List<MessageParam> messageParams;
}

