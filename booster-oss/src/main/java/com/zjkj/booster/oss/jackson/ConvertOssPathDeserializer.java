package com.zjkj.booster.oss.jackson;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.type.CollectionLikeType;
import com.zjkj.booster.oss.util.ConvertOssPathUtils;
import com.zjkj.booster.json.exception.JsonException;
import org.springframework.core.CollectionFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

/**
 * 处理前端入参的字符串文本，携带XSS攻击
 *
 * @author zhongym
 */
public class ConvertOssPathDeserializer extends StdDeserializer<Object> implements ContextualDeserializer {

    private final JavaType type;

    public ConvertOssPathDeserializer() {
        super(Object.class);
        this.type = null;
    }

    public ConvertOssPathDeserializer(JavaType type) {
        super(type);
        this.type = type;
    }

    @Override
    public Object deserialize(JsonParser jsonParser, DeserializationContext context) throws IOException, JsonProcessingException {
        if (type == null) {
            throw new JsonException("ConvertOssPathDeserializer未能解释到正确的type");
        }

        if (type.isTypeOrSubTypeOf(String.class)) {
            String value = jsonParser.getText();
            return ConvertOssPathUtils.extractPath(value);
        }

        if (type.isCollectionLikeType()) {
            // 校验集合泛型是否是String
            CollectionLikeType typ = (CollectionLikeType) type;
            if (!typ.getContentType().hasRawClass(String.class)) {
                throw new JsonException("@ConvertOssPath注解仅支持泛型为String的集合，例如:List<String>、Collection<String>、Set<String>:" + type.getRawClass());
            }
            // 构建集合实例
            Collection<String> result = CollectionFactory.createCollection(type.getRawClass(), String.class, 0);
            // 解释数据
            return parserCollection(result, jsonParser, context);
        }

        if (type.isTypeOrSubTypeOf(String[].class)) {
            return parserArray(jsonParser, context);
        }
        throw new JsonException("@ConvertOssPath不支持的类型:" + type.getRawClass());
    }

    private String[] parserArray(JsonParser p, DeserializationContext ctxt) throws JsonMappingException {
        Collection<String> result = parserCollection(new ArrayList<>(), p, ctxt);
        return result.toArray(String[]::new);
    }


    private Collection<String> parserCollection(Collection<String> result, JsonParser p, DeserializationContext ctxt) throws JsonMappingException {
        // Ok: must point to START_ARRAY
        if (!p.isExpectedStartArrayToken()) {
            if (p.currentToken() == JsonToken.VALUE_NULL) {
                return result;
            }
            return ctxt.reportInputMismatch(type, "@ConvertOssPath反序列化的值非[]结构");
        }

        try {
            while (true) {
                // First the common case:
                String value = p.nextTextValue();
                if (value != null) {
                    result.add(ConvertOssPathUtils.extractPath(value));
                    continue;
                }
                JsonToken t = p.currentToken();
                if (t == JsonToken.END_ARRAY) {
                    break;
                }
                if (t == JsonToken.VALUE_NULL) {
                    value = null;
                } else {
                    value = _parseString(p, ctxt);
                }
                result.add(ConvertOssPathUtils.extractPath(value));
            }
        } catch (Exception e) {
            throw JsonMappingException.wrapWithPath(e, result, result.size());
        }
        return result;
    }


    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext ctxt, BeanProperty beanProperty) {
        if (beanProperty != null) {
            return new ConvertOssPathDeserializer(beanProperty.getType());
        }
        return this;
    }


}
