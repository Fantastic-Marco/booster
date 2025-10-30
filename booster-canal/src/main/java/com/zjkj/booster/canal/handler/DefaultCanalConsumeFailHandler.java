package com.zjkj.booster.canal.handler;

import com.alibaba.fastjson.JSON;
import com.zjkj.booster.canal.message.CanalMqMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;

/**
 * @author : chazz
 * @date : 2021-04-25 9:51
 */
@Slf4j
public class DefaultCanalConsumeFailHandler implements CanalConsumeFailHandler {
    /**
     * 处理失败
     *
     * @param canalMqMessage canalMqMessage
     * @param ex             Exception
     */
    @Override
    @Async
    public void handleFail(final CanalMqMessage canalMqMessage, final Exception ex) {
        log.error("消费失败【{}】 \n  Exception ", JSON.toJSONString(canalMqMessage), ex);
    }
}
