package com.zjkj.booster.canal.rabbit;

import com.rabbitmq.client.Channel;
import com.zjkj.booster.canal.context.CanalListenerContext;
import com.zjkj.booster.canal.enums.CanalMqReplyMode;
import com.zjkj.booster.canal.util.RabbitMqReply;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.listener.api.ChannelAwareMessageListener;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/6/9 下午4:46
 */
@Slf4j
public class CanalMessageListener implements ChannelAwareMessageListener {
    private final CanalListenerContext canalListenerContext;
    private static final Map<CanalMqReplyMode, BiConsumer<Message, Channel>> MAP = new HashMap<>(4);

    public CanalMessageListener(final CanalListenerContext canalListenerContext) {
        this.canalListenerContext = canalListenerContext;
    }

    /**
     * Callback for processing a received Rabbit message.
     * <p>Implementors are supposed to process the given Message,
     * typically sending reply messages through the given Session.
     *
     * @param message the received AMQP message (never <code>null</code>)
     * @param channel the underlying Rabbit Channel (never <code>null</code>
     *                unless called by the stream listener container).
     */
    @Override
    public void onMessage(final Message message, final Channel channel) {
        try {
            RabbitMqReply.ack(message, channel);
            final var reply = canalListenerContext.handle(message);
            if (log.isInfoEnabled()) {
                log.info("监听消费结果\t{}", reply);
            }
            Optional.ofNullable(MAP.get(reply)).ifPresent(r -> r.accept(message, channel));
        } catch (Exception e) {
            RabbitMqReply.reject(message, channel);
            log.error("监听消费失败：", e);
        }
    }

    static {
        MAP.putIfAbsent(CanalMqReplyMode.REJECT, RabbitMqReply::reject);
        MAP.putIfAbsent(CanalMqReplyMode.REQUEUE, RabbitMqReply::requeue);
    }
}
