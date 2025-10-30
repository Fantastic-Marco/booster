package com.zjkj.booster.owl.exception;

import com.zjkj.booster.common.exception.BusinessException;
import lombok.Getter;
import lombok.Setter;

/**
 * mq告警异常
 * 使用是【exchange】【queue】选填二选一
 *
 * @author sxq
 * @date 2022/1/12 11:00 上午
 */
@Getter
@Setter
public class MQException extends BusinessException {

    private static final long serialVersionUID = -7036395584007595441L;
    /**
     * 告警的交换机
     */
    private String exchange;

    /**
     * 告警的队列
     */
    private String queue;

    /**
     * vhost
     */
    private String vhost;


    /**
     * 抛出异常
     *
     * @param exchange   交换机名称（生产者需要填充）
     * @param queue      队列名称（消费者需要填充）
     * @param vhost      vhost
     * @param errMessage 错误消息
     */
    public MQException(String exchange, String queue, String vhost, String errMessage) {
        super(errMessage);
        this.exchange = exchange;
        this.queue = queue;
        this.vhost = vhost;
    }

}
