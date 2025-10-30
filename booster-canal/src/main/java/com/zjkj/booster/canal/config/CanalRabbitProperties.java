package com.zjkj.booster.canal.config;


import com.zjkj.booster.common.exception.BusinessException;
import com.zjkj.booster.util.EmptyUtil;
import lombok.Data;

import java.util.List;

@Data
public class CanalRabbitProperties {
    /**
     * 是否开启canal rabbitmq监听
     */
    private Boolean enabled;

    /**
     * 是否开启异步执行
     * <pre>
     *     <ol>
     *         <li>true:concurrentConsumers和maxConcurrentConsumers才会生效</li>
     *     </ol>
     * </pre>
     */
    private Boolean enableAsync = true;
    /**
     * 当前消费数量
     */
    private Integer concurrentConsumers =2;
    /**
     * 最大消费数量
     */
    private Integer maxConcurrentConsumers =4;

    /**
     * 交换机
     */
    private String exchange;

    /**
     * 消息队列列表
     */
    private List<CanalQueue> queues;


    @Data
    public static class CanalQueue {
        /**
         * 消息队列名称
         */
        private String queue;
        /**
         * 与exchange绑定的路由key
         */
        private String routingKey;
        /**
         * 是否监听该队列
         */
        private Boolean isListener = true;
    }

    public void checkProperties() {
        if (EmptyUtil.isEmpty(this.exchange)) {
            throw new BusinessException("请配置交换机！");
        }
        if (EmptyUtil.isEmpty(this.queues)) {
            throw new BusinessException("请配置消息队列！");
        }
        this.queues.forEach(canalQueue -> {
            if (EmptyUtil.isEmpty(canalQueue.getQueue())) {
                throw new BusinessException("消息队列名不能空！");
            }
            if (EmptyUtil.isEmpty(canalQueue.getRoutingKey())) {
                throw new BusinessException("消息队列绑定路由key不能空！");
            }
        });
    }
}
