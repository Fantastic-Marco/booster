package com.zjkj.booster.canal.handler;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
public class CanalRejectedExecutionHandler implements RejectedExecutionHandler {
    @Override
    public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
        if (log.isWarnEnabled()){
            log.warn("异步线程池数和列队已满，拒绝进来，继续处理：{}", r.getClass());
        }
        if (!executor.isShutdown()) {
            r.run();
        }
    }
}
