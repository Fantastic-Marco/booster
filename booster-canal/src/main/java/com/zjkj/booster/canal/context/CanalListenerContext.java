package com.zjkj.booster.canal.context;


import com.alibaba.fastjson.JSON;
import com.zjkj.booster.canal.annotation.CanalEventListener;
import com.zjkj.booster.canal.enums.CanalMqReplyMode;
import com.zjkj.booster.canal.enums.CanalSQLTypeEnum;
import com.zjkj.booster.canal.handler.CanalConsumeFailHandler;
import com.zjkj.booster.canal.handler.CanalMsgLogHandler;
import com.zjkj.booster.canal.listener.DmlCanalEventListener;
import com.zjkj.booster.canal.listener.DmlCanalEventListenerHolder;
import com.zjkj.booster.canal.message.CanalMqMessage;
import com.zjkj.booster.canal.util.GenericUtil;
import com.zjkj.booster.util.EmptyUtil;
import com.zjkj.booster.util.reflect.ProxyUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.ApplicationContext;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * canal监听器上下文，自动装配spring.factories
 */
@Slf4j
@AllArgsConstructor
public class CanalListenerContext implements SmartInitializingSingleton {
    /**
     * 监听器集合
     */
    private final Map<String, DmlCanalEventListenerHolder> listenerHolderMap = new ConcurrentHashMap<>();
    private final ApplicationContext applicationContext;
    private final CanalConsumeFailHandler canalConsumeFailHandler;
    private final CanalMsgLogHandler canalMsgLogHandler;


    /**
     * 异步|同步-处理canal消息
     */
    public CanalMqReplyMode handle(Message message) {
        final CanalMqMessage canalMqMessage = parseCanalMqMessage(message);
        //canalMqMessage为空，丢弃消息
        if (canalMqMessage == null) {
            return CanalMqReplyMode.REJECT;
        }
        CanalSQLTypeEnum canalSQLTypeEnum = canalMqMessage.canalSQLType();
        //没有操作类型丢弃消息
        if (canalSQLTypeEnum == null) {
            return CanalMqReplyMode.REJECT;
        }
        return subscribe(canalMqMessage);
    }

    /**
     * 订阅canal消息
     *
     * @param canalMqMessage CanalMqMessage
     * @return CanalMqReplyMode  CanalMqReplyMode
     */
    @SuppressWarnings("rawtypes")
    public CanalMqReplyMode subscribe(CanalMqMessage canalMqMessage) {
        DmlCanalEventListenerHolder holder = getListenerHolder(canalMqMessage);
        //找不到对应canal表监听器
        if (holder == null) {
            return CanalMqReplyMode.REJECT;
        }
        DmlCanalEventListener listener = holder.getListener();
        Map<String, List<Object>> entityListMap = getEntityListMap(canalMqMessage, holder.getEntityCls());
        List<Object> data = entityListMap.get("data");
        List<Object> old = entityListMap.get("old");
        //数据为空
        if (EmptyUtil.isEmpty(data)) {
            return CanalMqReplyMode.REJECT;
        }
        CanalMqReplyMode replyMode = null;
        logMsg(canalMqMessage);
        try {
            switch (canalMqMessage.canalSQLType()) {
                case INSERT:
                    replyMode = listener.onInsert(data);
                    break;
                case UPDATE:
                    replyMode = listener.onUpdate(old, data);

                    break;
                case DELETE:
                    replyMode = listener.onDelete(data);
                    break;
                default:
                    replyMode = CanalMqReplyMode.ACK;
                    break;
            }
        } catch (Exception e) {
            handleFail(canalMqMessage, e);
        }
        return replyMode;
    }

    /**
     * 回调打印日志接口
     */
    private void logMsg(CanalMqMessage canalMqMessage) {
        try {
            if (canalMsgLogHandler != null) {
                canalMsgLogHandler.logMsg(canalMqMessage);
            }
        } catch (Exception e) {
            log.error("执行CanalMsgLogHandler处理器异常：", e);
        }
    }

    /**
     * 回调处理异常接口
     */
    private void handleFail(CanalMqMessage canalMqMessage, Exception e) {
        try {
            log.error("DmlCanalEventListener处理业务异常：", e);
            if (canalConsumeFailHandler != null) {
                canalConsumeFailHandler.handleFail(canalMqMessage, e);
            }
        } catch (Exception ex) {
            log.error("执行CanalConsumeFailHandler处理器异常：", ex);
        }
    }

    /**
     * 获取数据库表实体数据列表
     */
    private Map<String, List<Object>> getEntityListMap(CanalMqMessage canalMqMessage, Class<Object> entityCls) {
        Map<String, List<Object>> entityListMap = new HashMap<>();
        try {
            List<Map<String, Object>> data = canalMqMessage.getData();
            List<Map<String, Object>> old = canalMqMessage.getOld();
            if (EmptyUtil.isNotEmpty(data)) {
                List<Object> dataList = JSON.parseArray(JSON.toJSONString(data), entityCls);
                entityListMap.put("data", dataList);
            }
            if (EmptyUtil.isNotEmpty(old)) {
                List<Object> oldList = JSON.parseArray(JSON.toJSONString(old), entityCls);
                entityListMap.put("old", oldList);
            }
        } catch (Exception e) {
            log.error("解析canal 实体信息失败：", e);
        }
        return entityListMap;
    }

    /**
     * 解析Canal消息
     *
     * @param message Message
     * @return CanalMqMessage
     */
    private CanalMqMessage parseCanalMqMessage(Message message) {
        CanalMqMessage msg = null;
        String body = null;
        try {
            body = new String(message.getBody(), StandardCharsets.UTF_8);
            if (EmptyUtil.isNotEmpty(body)) {
                msg = JSON.parseObject(body, CanalMqMessage.class);
                CanalSQLTypeEnum sqlTypeEnum = msg.canalSQLType();
                String action = sqlTypeEnum != null ? sqlTypeEnum.getDesc() : "Unknown";
                log.info("canal推送消息--【{}】Table：【{}】--MQ：{}", action, msg.getTable(), body);
            }
        } catch (Exception e) {
            log.info("canal推送消息--MQ：{}", body);
            log.error("解析canal消息失败：", e);
        }
        return msg;
    }

    private DmlCanalEventListenerHolder getListenerHolder(CanalMqMessage canalMqMessage) {
        return listenerHolderMap.get(canalMqMessage.getDatabase() + ":" + canalMqMessage.getTable());
    }

    /**
     * Invoked right at the end of the singleton pre-instantiation phase,
     * with a guarantee that all regular singleton beans have been created
     * already. {@link ListableBeanFactory#getBeansOfType} calls within
     * this method won't trigger accidental side effects during bootstrap.
     * <p><b>NOTE:</b> This callback won't be triggered for singleton beans
     * lazily initialized on demand after {@link BeanFactory} bootstrap,
     * and not for any other bean scope either. Carefully use it for beans
     * with the intended bootstrap semantics only.
     */
    @Override
    public void afterSingletonsInstantiated() {
        Map<String, Object> beansWithAnnotation = applicationContext.getBeansWithAnnotation(CanalEventListener.class);
        beansWithAnnotation.values().forEach(o -> {
            if (o instanceof DmlCanalEventListener) {
                //listener 有可能是动态代理对象
                DmlCanalEventListener<?> listener = (DmlCanalEventListener<?>) o;
                DmlCanalEventListener<?> target = (DmlCanalEventListener<?>) ProxyUtil.getTarget(listener);
                if (target != null) {
                    CanalEventListener eventListener = target.getClass().getAnnotation(CanalEventListener.class);
                    DmlCanalEventListenerHolder holder = new DmlCanalEventListenerHolder(eventListener);
                    Class<Object> entityClass = GenericUtil.getCanalHandleEntityClass(target);
                    holder.setEntityCls(entityClass);
                    holder.setListener(listener);
                    listenerHolderMap.put(holder.getListenerKey(), holder);
                }
            }
        });
    }
}
