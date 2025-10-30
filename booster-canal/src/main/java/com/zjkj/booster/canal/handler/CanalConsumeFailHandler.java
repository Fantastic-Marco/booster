package com.zjkj.booster.canal.handler;

import com.zjkj.booster.canal.message.CanalMqMessage;
import org.springframework.scheduling.annotation.Async;

/**
 * 消费失败处理器
 *
 * @author : chazz
 * @date : 2021-04-25 9:51
 */
@FunctionalInterface
public interface CanalConsumeFailHandler {

    /**
     * 处理失败
     *
     * @param canalMqMessage canalMqMessage
     * @param ex Exception
     */
    @Async
    void handleFail(CanalMqMessage canalMqMessage, Exception ex);
}
