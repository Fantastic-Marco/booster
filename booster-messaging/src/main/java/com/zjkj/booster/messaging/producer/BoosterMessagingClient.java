package com.zjkj.booster.messaging.producer;

import com.zjkj.booster.common.protocol.DataResponse;
import com.zjkj.booster.messaging.constants.MessagingConstants;
import com.zjkj.booster.messaging.dto.SendMessage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午4:24
 */
public interface BoosterMessagingClient {
    String CONTEXT_ID = "boosterRabbitClient" ;
    String NAME = MessagingConstants.APPLICATION_NAME ;
    String PATH = MessagingConstants.INNER_BASE_PATH + "/producer" ;
    /**
     * 发送消息
     *
     * @param message 消息
     * @return 结果
     */
    @PostMapping("/send")
    DataResponse<Boolean> send(@RequestBody @Valid final SendMessage message);
}
