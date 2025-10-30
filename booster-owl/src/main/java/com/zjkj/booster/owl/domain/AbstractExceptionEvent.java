package com.zjkj.booster.owl.domain;

import com.zjkj.booster.owl.datacarrier.ExceptionMessageEvent;
import lombok.Data;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午2:23
 */
@Data
public abstract class AbstractExceptionEvent implements ExceptionMessageEvent {

    private String traceId;
    private String swTraceId;
    private String time;

    public AbstractExceptionEvent() {
        this.swTraceId = swTraceId();
        this.traceId = traceId();
        this.time = time();
    }
}
