package com.zjkj.booster.owl.domain;

import com.zjkj.booster.owl.datacarrier.ExceptionMessageEvent;
import com.zjkj.booster.owl.OriginType;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午2:06
 */
@Data
@AllArgsConstructor
public class MqAlertMessage implements ExceptionMessageEvent {
    /**
     * 队列名称
     */
    private String exchange;
    /**
     * 队列名称
     */
    private String queue;

    /**
     * vhost
     */
    private String vhost;
    /**
     * 告警原因
     */
    private String alarmReason;
    @Override
    public MqAlertMessage source() {
        return this;
    }

    @Override
    public OriginType type() {
        return OriginType.ALARM;
    }
}
