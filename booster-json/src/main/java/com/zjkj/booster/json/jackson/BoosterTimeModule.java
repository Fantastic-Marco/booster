package com.zjkj.booster.json.jackson;

import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.DateSerializer;
import com.zjkj.booster.json.jackson.deser.BoosterDateDeserializer;
import com.zjkj.booster.json.jackson.deser.BoosterLocalDateDeserializer;
import com.zjkj.booster.json.jackson.deser.BoosterLocalDateTimeDeserializer;
import com.zjkj.booster.json.jackson.deser.BoosterLocalTimeDeserializer;
import com.zjkj.booster.json.jackson.ser.BoosterLocalDateSerializer;
import com.zjkj.booster.json.jackson.ser.BoosterLocalDateTimeSerializer;
import com.zjkj.booster.json.jackson.ser.BoosterLocalTimeSerializer;
import com.zjkj.booster.json.jackson.ser.BoosterToStringSerializer;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

/**
 * @author zhongym
 */
public class BoosterTimeModule extends SimpleModule {


    /**
     * 指定序列化规则
     */
    public BoosterTimeModule() {
        super("BoosterTimeModule");
        // ======================= 时间规则 ===============================
        this.addSerializer(Date.class, DateSerializer.instance);
        this.addDeserializer(Date.class, new BoosterDateDeserializer());

        this.addSerializer(LocalDate.class, new BoosterLocalDateSerializer());
        this.addDeserializer(LocalDate.class, new BoosterLocalDateDeserializer());

        this.addSerializer(LocalTime.class, new BoosterLocalTimeSerializer());
        this.addDeserializer(LocalTime.class, new BoosterLocalTimeDeserializer());

        this.addSerializer(LocalDateTime.class, new BoosterLocalDateTimeSerializer());
        this.addDeserializer(LocalDateTime.class, new BoosterLocalDateTimeDeserializer());
    }
}
