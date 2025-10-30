package com.zjkj.booster.message.producer;

import com.zjkj.booster.message.dto.MqMessage;

/**
 * 消费生产者
 * <p>
 * example：
 * <pre>{@code
 *   @Autowired
 *   private MessageProducer messageProducer;
 *
 *   @Transactional
 *   public void doBuz(){
 *       //事务方法处理
 *
 *       //事务提交后发送mq
 *       messageProducer.sendOnAfterCommit(MqMessage.build(
 *               "exchange_test",
 *               "Key_test",
 *               Json.serialize((new Demo())
 *       ));
 *   }
 *
 * }</pre>
 *
 * @author zhongym
 */
public interface MessageProducer {

    /**
     * 在当前业务事务提交后发送
     * <p>
     * 如果当前不存在事务，会报错 <br/>
     * 如果业务事务回滚后，不会保存日志，mq也不会发送
     *
     * @param req 消息请求
     */
    void sendOnAfterCommit(MqMessage req);

    /**
     * 在当前业务事务下保存完日志后，马上发送mq
     * <pre>
     * 如果当前不存在事务：
     *   不会报错，正常保存日志、发送mq
     * 如果当前存在业务事务：
     *    1、如果业务事务正常提交，会保存日志
     *    2、如果业务事务回滚后，不会保存日志
     * </pre>
     *
     * @param req 消息请求
     */
    void sendOnNow(MqMessage req);

    /**
     * 在全新的事务下保存日志、马上发送mq
     *
     * @param req 消息请求
     */
    void sendOnNewTransaction(MqMessage req);

    /**
     * 只发送mq、不保存日志
     *
     * @param req 消息请求
     */
    void sendMessage(MqMessage req);

}
