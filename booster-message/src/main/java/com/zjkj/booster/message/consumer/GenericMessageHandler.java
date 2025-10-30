package com.zjkj.booster.message.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zjkj.booster.json.Json;
import com.zjkj.booster.json.exception.JsonException;
import com.zjkj.booster.message.dto.MqMessage;
import com.zjkj.booster.util.spring.context.SpringContextHolder;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

/**
 * 泛型消费者
 *<p/>
 * 例子：
 * <pre>{@code
 * @Slf4j
 * @Component
 * @RequiredArgsConstructor
 * @RabbitListener(bindings = @QueueBinding(
 *         exchange = @Exchange(name = DataViewMqConstants.DEMO_EXCHANGE),
 *         value = @Queue(DataViewMqConstants.Queue.DEMO_QUEUE),
 *         key = DataViewMqConstants.DEMO_EXCHANGE
 * ))
 * public class DemoListener extends GenericMessageHandler<DataDto> {
 *
 *     @Override
 *     public void onHandle(MqMessage mq,DataDto dto) {
 *         log.info("接收到信息变更 === CreateCustomerReq ==={}", mq.getMqContent());
 *     }
 *
 *     @Override
 *     public String getBizType() {
 *         return "DEMO";
 *     }
 * }
 * }</pre>
 *
 * @author zhongym
 */
public abstract class GenericMessageHandler<T> extends BaseMessageHandler {
    protected final Type type;

    {
        Type superClass = getClass().getGenericSuperclass();
        if (superClass instanceof Class<?>) {
            throw new IllegalArgumentException("Internal error: " + getClass().getSimpleName() + " constructed without actual type information");
        }
        type = ((ParameterizedType) superClass).getActualTypeArguments()[0];
    }

    @Override
    public final void onHandle(MqMessage message) {
        T dto = parseDto(message.getMqContent());
        SpringContextHolder.getBean(getClass()).onHandle(message, dto);
    }

    protected T parseDto(String mqContent) {
        try {
            ObjectMapper objectMapper = Json.getSource();
            JavaType valueType = objectMapper.getTypeFactory().constructType(getType());
            return objectMapper.readValue(mqContent, valueType);
        } catch (JsonProcessingException e) {
            throw new JsonException(e);
        }
    }

    public Type getType() {
        return type;
    }

    public abstract void onHandle(MqMessage message, T dto);

}
