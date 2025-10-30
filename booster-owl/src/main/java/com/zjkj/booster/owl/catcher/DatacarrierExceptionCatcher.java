package com.zjkj.booster.owl.catcher;

import com.zjkj.booster.owl.datacarrier.ExceptionMessageEvent;
import com.zjkj.booster.owl.datacarrier.ExceptionMessageProducer;
import lombok.AllArgsConstructor;


/**
 * 机器人异常捕获器
 *
 * @author qinkangdeid
 * @date 2021/12/11
 */
@AllArgsConstructor
public class DatacarrierExceptionCatcher implements ExceptionCatcher {
    private final ExceptionMessageProducer messageProducer;

    @Override
    public void report(final ExceptionMessageEvent event) {
        this.messageProducer.send(event);
    }
}
