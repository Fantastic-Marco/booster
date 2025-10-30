package com.zjkj.booster.owl.datacarrier;


import com.lmax.disruptor.EventFactory;
import com.zjkj.booster.common.datacarrier.ObjectEvent;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午2:13
 */
public class ExceptionMessageFactory implements EventFactory<ObjectEvent<ExceptionMessageEvent>> {
    @Override
    public ObjectEvent<ExceptionMessageEvent> newInstance() {
        return new ObjectEvent<>();
    }
}
