package com.zjkj.booster.messaging.producer;

import com.zjkj.booster.messaging.dto.SendMessage;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:51
 */

public interface ProducerService {
    boolean send(final SendMessage message);
}
