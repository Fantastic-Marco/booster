package com.zjkj.booster.common.annotation;


import com.zjkj.booster.common.enums.SensitiveType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * <pre>
 *     脱敏注解<br/>
 *     打上该注解的字段在使用Json(jackson)序列化的时候会自动打码
 * </pre>
 * <pre>
 *     例子:
 *     {@code
 *      public class Test {
 *          // 电话
 *          @Sensitive(type = SensitiveTypeEnum.MOBILE_PHONE)
 *          private String phone;
 *      }
 *     }
 *     序列化输出 : {"phone": "182****6020"}
 * </pre>

 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/15 下午4:22
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Sensitive {
    /**
     * 脱敏数据类型, 非Customer时, 将忽略 refixNoMaskLen 和 suffixNoMaskLen 和 maskStr
     */
    SensitiveType type() default SensitiveType.CUSTOMER;

    /**
     * 前置不需要打码的长度
     */
    int prefixNoMaskLen() default 0;

    /**
     * 后置不需要打码的长度
     */
    int suffixNoMaskLen() default 0;

    /**
     * 用什么打码
     */
    String maskStr() default "*";

}
