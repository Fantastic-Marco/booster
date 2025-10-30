package com.zjkj.booster.canal.rabbit;

import com.zjkj.booster.canal.config.CanalRabbitProperties;
import com.zjkj.booster.util.EmptyUtil;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.listener.AbstractMessageListenerContainer;

import java.util.List;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/6/9 下午4:40
 */
public class CanalMessageDeclare {
    private final AmqpAdmin amqpAdmin;
    private final CanalRabbitProperties canalRabbitProperties;
    private final AbstractMessageListenerContainer container;

    public CanalMessageDeclare(final AmqpAdmin amqpAdmin, final CanalRabbitProperties canalRabbitProperties,
                               final AbstractMessageListenerContainer container) {
        canalRabbitProperties.checkProperties();
        this.amqpAdmin = amqpAdmin;
        this.canalRabbitProperties = canalRabbitProperties;
        this.container = container;

    }

    public void declareAndBinding () {
        //创建队列，交换机，并且绑定
        TopicExchange topicExchange = new TopicExchange(canalRabbitProperties.getExchange());
        amqpAdmin.declareExchange(topicExchange);
        List<CanalRabbitProperties.CanalQueue> queues = canalRabbitProperties.getQueues();
        if (EmptyUtil.isEmpty(queues)) {
            return;
        }
        queues.forEach(canalQueue -> {
            Queue queue = new Queue(canalQueue.getQueue());
            amqpAdmin.declareQueue(queue);
            amqpAdmin.declareBinding(BindingBuilder.bind(queue).to(topicExchange).with(canalQueue.getRoutingKey()));
            if (Boolean.TRUE.equals(canalQueue.getIsListener())) {
                //监听队列
                container.addQueues(queue);
            }
        });
    }
}
