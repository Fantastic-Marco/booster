package com.zjkj.booster.canal.handler;

import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Canal异步执行器
 */
public class CanalTaskExecutor extends ThreadPoolTaskExecutor {

    private static final long serialVersionUID = 1184839114424965247L;

    public CanalTaskExecutor() {
        //核心线程数
        super.setCorePoolSize(5);
        //最大线程数
        super.setMaxPoolSize(20);
        //线程最大空闲时间
        super.setKeepAliveSeconds(60);
        //队列大小
        super.setQueueCapacity(10000);
        //线程名称前缀
        super.setThreadNamePrefix("canal-async-thread-pool-");
        // 设置线程池的拒绝策略为CallerRunsPolicy
        super.setRejectedExecutionHandler(new CanalRejectedExecutionHandler());
        super.initialize();
    }
}
