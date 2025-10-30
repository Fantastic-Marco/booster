package com.zjkj.booster.json.jackson.modifier;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import com.fasterxml.jackson.databind.ser.BeanSerializerModifier;
import com.zjkj.booster.json.jackson.ser.BoosterNullSerializer;
import com.zjkj.booster.util.Types;

import java.util.Collection;
import java.util.List;


/**
 * 修改属性 null值序列化器
 * <p>
 * 作用于所有序列化过程, 提供空值序列化器.
 * <p>
 * 1. 数字｜字符串 ""
 * 2. 布尔 false
 * 3. 集合 []
 * 4. 其它空对象 null
 *
 * @author zhongym
 */

public class BoosterSerializerModifier extends BeanSerializerModifier {


    @Override
    public List<BeanPropertyWriter> changeProperties(SerializationConfig config,
                                                     BeanDescription beanDesc,
                                                     List<BeanPropertyWriter> beanProperties) {
        beanProperties.forEach(property -> {
            Class<?> typeClass = property.getType().getRawClass();

            if (Types.isNumeric(typeClass) ||
                    Types.isInstanceOf(typeClass, String.class)) {
                property.assignNullSerializer(BoosterNullSerializer.STRING_DEFAULT_SERIALIZER);
                return;
            }

            if (Types.isBoolean(typeClass)) {
                property.assignNullSerializer(BoosterNullSerializer.BOOL_DEFAULT_SERIALIZER);
                return;
            }

            if (Types.isInstanceOf(typeClass, Collection.class)) {
                property.assignNullSerializer(BoosterNullSerializer.COLLECTION_DEFAULT_SERIALIZER);
                return;
            }

            property.assignNullSerializer(BoosterNullSerializer.OBJECT_DEFAULT_SERIALIZER);
        });
        return beanProperties;
    }
}
