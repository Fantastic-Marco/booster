package com.zjkj.booster.util.spring.bean;


import com.zjkj.booster.util.Types;
import com.zjkj.booster.util.reflect.Fields;
import com.zjkj.booster.util.reflect.Methods;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Setter;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

/**
 * 实体自省实体, 记录属性及其 getter/setter
 *
 * @author itfinally
 */
@Data
@Setter(AccessLevel.NONE)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public final class JavaBeanInfo {

    private final Field field;

    private final Method getterMethod;

    private final Method setterMethod;

    public void setValue(Object instance, Object value) {
        assertDeclaredClass(Objects.requireNonNull(instance, "实例对象不可为空"));

        if (Objects.nonNull(setterMethod)) {
            Methods.invoke(setterMethod, instance, value);

        } else {
            Fields.set(field, instance, value);
        }
    }

    public <T> T getValue(Object instance) {
        assertDeclaredClass(Objects.requireNonNull(instance, "实例对象不可为空"));

        if (Objects.nonNull(getterMethod)) {
            return Methods.invoke(getterMethod, instance);

        } else {
            return Fields.get(field, instance);
        }
    }

    private void assertDeclaredClass(Object instance) {
        if (!Types.isInstanceOf(instance, field.getDeclaringClass())) {
            throw new IllegalArgumentException("当前给出的实例对象并没有声明对应的属性, "
                    + instance.getClass().getName() + " -> " + field.getName());
        }
    }
}
