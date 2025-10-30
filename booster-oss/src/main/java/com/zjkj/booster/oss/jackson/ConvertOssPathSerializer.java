package com.zjkj.booster.oss.jackson;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.zjkj.booster.oss.util.ConvertOssPathUtils;
import com.zjkj.booster.json.exception.JsonException;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 处理前端入参的字符串文本，携带XSS攻击
 *
 * @author zhongym
 */
public class ConvertOssPathSerializer extends JsonSerializer<Object> implements ContextualSerializer {

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        // 简单的字符串类型
        if (value instanceof String) {
            String str = (String) value;
            gen.writeString(convert(str));
        }
        // 字符串集合类型
        else if (value instanceof Collection) {
            List<String> list = ((Collection<?>) value).stream()
                    .peek(it -> {
                        if (!(it instanceof String)) {
                            throw new JsonException("对象List<T> 中的泛型不是String类型");
                        }
                    })
                    .map(it -> convert((String) it))
                    .collect(Collectors.toList());
            gen.writeObject(list);
        }
        // 字符串数据
        else if (value instanceof String[]) {
            String[] objects = Arrays.stream((String[]) value)
                    .map(this::convert)
                    .toArray(String[]::new);
            gen.writeObject(objects);
        }
        // other不支持的类型
        else {
            throw new JsonException("@ConvertOssPath所在字段类型不支持，当前类型:" + value.getClass());
        }

    }

    private String convert(String str) {
        return ConvertOssPathUtils.convertOssUrl(str);
    }


    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) throws JsonMappingException {
//        if (property != null) {
//            ConvertOssPath annotation = property.getAnnotation(ConvertOssPath.class);
//            if (annotation == null) {
//                annotation = property.getContextAnnotation(ConvertOssPath.class);
//            }
//            if (annotation != null) {
//                return this;
//            }
//        }
        return this;
    }
}
