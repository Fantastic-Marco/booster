package com.zjkj.booster.json.jackson;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.DateSerializer;
import com.zjkj.booster.json.jackson.deser.BoosterDateDeserializer;
import com.zjkj.booster.json.jackson.deser.BoosterLocalDateDeserializer;
import com.zjkj.booster.json.jackson.deser.BoosterLocalDateTimeDeserializer;
import com.zjkj.booster.json.jackson.deser.BoosterLocalTimeDeserializer;
import com.zjkj.booster.json.jackson.ser.BoosterToStringSerializer;
import com.zjkj.booster.json.jackson.ser.BoosterLocalDateSerializer;
import com.zjkj.booster.json.jackson.ser.BoosterLocalDateTimeSerializer;
import com.zjkj.booster.json.jackson.ser.BoosterLocalTimeSerializer;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

/**
 * @author zhongym
 */
public class BoosterNumberModule extends SimpleModule {

    private static final long serialVersionUID = -8746439547680282437L;

    /**
     * 指定序列化规则
     */
    public BoosterNumberModule() {
        super("BoosterNumberModule");
        //======================= 数字类型序列化成string ===========================
        this.addSerializer(Byte.class, BoosterToStringSerializer.instance);
        this.addSerializer(byte.class, BoosterToStringSerializer.instance);
        this.addSerializer(Short.class, BoosterToStringSerializer.instance);
        this.addSerializer(short.class, BoosterToStringSerializer.instance);
        this.addSerializer(Float.class, BoosterToStringSerializer.instance);
        this.addSerializer(float.class, BoosterToStringSerializer.instance);
        this.addSerializer(Double.class, BoosterToStringSerializer.instance);
        this.addSerializer(double.class, BoosterToStringSerializer.instance);
        this.addSerializer(Integer.class, BoosterToStringSerializer.instance);
        this.addSerializer(int.class, BoosterToStringSerializer.instance);
        this.addSerializer(Long.class, BoosterToStringSerializer.instance);
        this.addSerializer(long.class, BoosterToStringSerializer.instance);
        this.addSerializer(BigInteger.class, BoosterToStringSerializer.instance);
        this.addSerializer(BigDecimal.class, BoosterToStringSerializer.instance);
    }

}
