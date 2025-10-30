package com.zjkj.booster.common.datacarrier;

import lombok.Data;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/26 下午5:32
 */
@Data
public class ObjectEvent<T> {
    private T event;

    public void clear() {
        this.event = null;
    }
}