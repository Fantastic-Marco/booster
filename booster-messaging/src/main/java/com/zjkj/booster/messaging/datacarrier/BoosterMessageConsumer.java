package com.zjkj.booster.messaging.datacarrier;

import com.lmax.disruptor.EventHandler;
import com.zjkj.booster.common.datacarrier.ObjectEvent;
import com.zjkj.booster.common.user.UserContentBroker;
import com.zjkj.booster.messaging.context.BoosterMessagingListenerContext;
import com.zjkj.booster.messaging.domain.ListenerBody;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.Optional;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午5:41
 */
@Slf4j
@AllArgsConstructor
public class BoosterMessageConsumer implements EventHandler<ObjectEvent<BoosterMessageEvent>> {
    private final BoosterMessagingListenerContext boosterMessagingListenerContext;

    @Override
    public void onEvent(ObjectEvent<BoosterMessageEvent> event, long sequence, boolean endOfBatch) {
        this.exec(event.getEvent());
    }

    private void exec(final BoosterMessageEvent message) {
        Optional.ofNullable(this.boosterMessagingListenerContext.getListenerByCode(message.getCode()))
                .ifPresent(listener -> {
                    final var user = message.getUser();
                    final var body = new ListenerBody(message.getBody(), message.getCode());
                    if (Objects.isNull(user)) {
                        listener.handle(body);
                    } else {
                        UserContentBroker.runAs(user, () -> listener.handle(body));
                    }
                });
    }
}
