package com.zjkj.booster.message.dto;

import com.zjkj.booster.message.enums.MqTypeEnum;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhongym
 */
@Data
@Accessors(chain = true)
public class MqRetryReq implements Serializable {
    private static final long serialVersionUID = 8163213608532169142L;
    /**
     * 指定重试的消息id
     */
    private List<Long> messageIds;

    /**
     * 处理条数
     */
    private int pageSize = 10;

    /**
     * 最大重试次数
     */
    private int maxRetry = 3;

    /**
     * 消息类型
     */
    private MqTypeEnum type;
}
