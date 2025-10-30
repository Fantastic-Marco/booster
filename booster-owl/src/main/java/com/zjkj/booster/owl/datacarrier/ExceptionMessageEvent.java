package com.zjkj.booster.owl.datacarrier;

import com.zjkj.booster.logging.trace.LogTracker;
import com.zjkj.booster.owl.OriginType;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/26 下午6:04
 */
@FunctionalInterface
public interface ExceptionMessageEvent {
    Object source();

    default String traceId() {
        final var id = LogTracker.getTrackSettings().getOrDefault("X-B3-TraceId", "暂无错误码");
        return Objects.isNull(id) ? "" :id ;
    }

    default String swTraceId() {
        return TraceContext.traceId();
    }

    default String time() {
        return LocalDateTime.now().toString();
    }

    default OriginType type() {
        return OriginType.EXCEPTION;
    }
}
