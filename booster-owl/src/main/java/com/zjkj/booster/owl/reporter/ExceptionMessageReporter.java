package com.zjkj.booster.owl.reporter;


import com.zjkj.booster.owl.ReportPayload;

import java.util.function.Consumer;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午5:46
 */
@FunctionalInterface
public interface ExceptionMessageReporter extends Consumer<ReportPayload> {
}
