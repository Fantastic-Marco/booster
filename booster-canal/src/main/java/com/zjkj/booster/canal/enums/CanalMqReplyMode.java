package com.zjkj.booster.canal.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Canal 消息答应模式
 * @author ：chazz
 * @version :1.0
 */
@Getter
@AllArgsConstructor
public enum CanalMqReplyMode {
    /**
     * 正常答应
     */
    ACK("ACK", "正常答应", null),
    /**
     * 重回队列
     */
    REQUEUE("REQUEUE", "重回队列", null),
    /**
     * 重试三次
     */
    RETRY("RETRY", "重试三次", 3),
    /**
     * 拒绝并丢弃
     */
    REJECT("REJECT", "拒绝并丢弃", null),
    ;

    /**
     * 答应模式
     */
    private final String mode;
    /**
     * 描述
     */
    private final String desc;
    /**
     * 重试次数
     */
    private final Integer tryCount;

}
