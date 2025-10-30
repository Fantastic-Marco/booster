package com.zjkj.booster.messaging.context;

import cn.hutool.core.util.StrUtil;
import com.zjkj.booster.common.annotation.MQListener;
import com.zjkj.booster.messaging.consumer.MessagingListener;
import com.zjkj.booster.util.reflect.ObjectUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午4:19
 */
@Slf4j
@AllArgsConstructor
public class BoosterMessagingListenerContext implements ApplicationContextAware {
    private final Map<String, MessagingListener> ListenerMap = new ConcurrentHashMap<>();
    private final AtomicBoolean started = new AtomicBoolean(Boolean.FALSE);

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        if (started.compareAndSet(Boolean.FALSE, Boolean.TRUE)) {
            final Map<String, Object> listenerMaps = applicationContext.getBeansWithAnnotation(MQListener.class);
            if (listenerMaps.isEmpty()) {
                log.warn("MQ消息监听为空");
                return;
            }
            listenerMaps.values().stream()
                    .filter(MessagingListener.class::isInstance)
                    .forEach(v -> this.register(this.getListener(v)));
        }
    }


    public MessagingListener getListenerByCode(final String code) {
        if (StrUtil.isEmpty(code)) {
            return null;
        }
        return this.ListenerMap.get(code);
    }

    public boolean existListener(final String code) {
        if (StrUtil.isEmpty(code)) {
            return Boolean.FALSE;
        }
        return this.ListenerMap.containsKey(code);
    }

    private void register(final MessagingListener target) {
        if (Objects.isNull(target)) {
            return;
        }
        final var listener = target.getClass().getAnnotation(MQListener.class);
        if (Objects.isNull(listener)) {
            return;
        }
        final var code = listener.configCode();
        if (StrUtil.isEmpty(code)) {
            return;
        }
        this.ListenerMap.putIfAbsent(code, target);
    }

    private MessagingListener getListener(final Object obj) {
        try {
            final var target = ObjectUtils.getTarget(obj);
            if (Objects.isNull(target)) {
                return null;
            }
            return (MessagingListener) target;
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
        }
        return null;
    }
}
