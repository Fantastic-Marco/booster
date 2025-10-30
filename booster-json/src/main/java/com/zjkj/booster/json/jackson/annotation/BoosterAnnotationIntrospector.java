package com.zjkj.booster.json.jackson.annotation;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;

import java.util.Objects;

/**
 * <pre>
 *     脱敏注解处理器
 * </pre>
 * <pre>
 *     例子:
 *     {@code
 *      public class Test {
 *          public static void main(String[] args) {
 *              final var mapper = new ObjectMapper();
 *              final var ai = mapper.getSerializationConfig().getAnnotationIntrospector();
 *              final var sai = AnnotationIntrospectorPair.create(ai, new BoosterAnnotationIntrospector());
 *              mapper.setAnnotationIntrospector(sai);
 *          }
 *      }
 *     }
 * </pre>
 * <pre>
 *     作用等同于: @JsonSerialize(using = SensitiveSerialize.class)
 * </pre>
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/17 上午10:33
 */
public class BoosterAnnotationIntrospector extends JacksonAnnotationIntrospector {
    private static final long serialVersionUID = -4395632183856890584L;

    /**
     * Method for getting a serializer definition on specified method
     * or field. Type of definition is either instance (of type {@link JsonSerializer})
     * or Class (of {@code Class<JsonSerializer>} implementation subtype);
     * if value of different type is returned, a runtime exception may be thrown by caller.
     *
     * @param am
     */
    @Override
    public Object findSerializer(final Annotated am) {
        var serializer = AnnotationJacksonHandlers.findSerializer(am);
        if (Objects.nonNull(serializer)) {
            return serializer;
        }
        return super.findSerializer(am);
    }

    @Override
    public Object findDeserializer(Annotated a) {
        var deserializer = AnnotationJacksonHandlers.findDeserializer(a);
        if (Objects.nonNull(deserializer)) {
            return deserializer;
        }
        return super.findDeserializer(a);
    }
}
