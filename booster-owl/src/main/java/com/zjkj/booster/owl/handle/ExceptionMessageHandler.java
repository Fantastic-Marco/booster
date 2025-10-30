package com.zjkj.booster.owl.handle;

import com.zjkj.booster.owl.datacarrier.ExceptionMessageEvent;
import com.zjkj.booster.owl.ReportPayload;

import java.util.function.Function;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/26 下午6:14
 */
@FunctionalInterface
public interface ExceptionMessageHandler extends Function<ExceptionMessageEvent, ReportPayload> {
}
