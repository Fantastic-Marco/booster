package com.zjkj.booster.messaging.consumer;

import com.zjkj.booster.messaging.domain.ListenerBody;

/**
 * <pre>
 *      {@code
 *          @Component
 *          @Slf4j
 *          @MQListener(configCode = "TEST_RABBIT")
 *          @AllArgsConstructor
 *          public class TestListener implements MessagingListener {
 *              private final TestService testService;
 *              // 这里实现你的业务逻辑
 *              @Override
 *              public void handle(final ListenerBody body) {
 *                  testService.exec(body);
 *              }
 *          }
 *      }
 * </pre>
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:02
 */
@FunctionalInterface
public interface MessagingListener {
    /**
     * 消息处理方法
     * @param body 报文
     */
    void handle(final ListenerBody body);
}