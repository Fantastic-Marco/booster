package com.zjkj.booster.messaging.producer;

import com.zjkj.booster.messaging.dto.SendMessage;
import lombok.extern.slf4j.Slf4j;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/18 上午9:52
 */
@Slf4j
public class BoosterProducerServiceImpl implements ProducerService {
    private final BoosterMessagingClient boosterMessagingClient;

    public BoosterProducerServiceImpl(BoosterMessagingClient boosterMessagingClient) {
        this.boosterMessagingClient = boosterMessagingClient;
    }

    @Override
    public boolean send(SendMessage message) {
        final var resp = this.boosterMessagingClient.send(message);
        return resp.checkAndGet();
    }

}
