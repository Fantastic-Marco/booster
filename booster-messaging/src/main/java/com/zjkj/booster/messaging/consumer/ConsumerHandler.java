package com.zjkj.booster.messaging.consumer;

import com.zjkj.booster.common.annotation.api.InnerApi;
import com.zjkj.booster.common.protocol.DataResponse;
import com.zjkj.booster.messaging.constants.MessagingConstants;
import com.zjkj.booster.messaging.datacarrier.BoosterMessageProducer;
import com.zjkj.booster.messaging.dto.MessageBody;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:57
 */
@InnerApi
@RestController
@AllArgsConstructor
public class ConsumerHandler {
    private final BoosterMessageProducer boosterMessageProducer;

    /**
     * 处理
     *
     * @param message 消息
     * @return 结果
     */
    @PostMapping(value = {MessagingConstants.INVOKE_PATH})
    public DataResponse<Boolean> handle(@RequestBody @Valid final MessageBody message) {
        boosterMessageProducer.publish(message);
        return DataResponse.ok();
    }
}
