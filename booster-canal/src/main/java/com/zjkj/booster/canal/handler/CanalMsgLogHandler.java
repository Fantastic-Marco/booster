package com.zjkj.booster.canal.handler;


import com.zjkj.booster.canal.message.CanalMqMessage;

/**
 * 记录message消息
 *
 * @author : chazz
 * @date : 2021-04-25 9:51
 */
@FunctionalInterface
public interface CanalMsgLogHandler {

    /**
     * 记录日志
     *
     * @param canalMqMessage canalMqMessage
     */
    void logMsg(CanalMqMessage canalMqMessage);
}
