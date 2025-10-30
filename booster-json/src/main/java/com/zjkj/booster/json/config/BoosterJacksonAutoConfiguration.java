package com.zjkj.booster.json.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.zjkj.booster.json.jackson.*;
import com.zjkj.booster.json.jackson.annotation.BoosterAnnotationIntrospector;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.util.ArrayList;
import java.util.Locale;
import java.util.TimeZone;

import static com.zjkj.booster.common.constant.DatePatternConstants.ASIA_SHANGHAI;


/**
 * @author zhongym
 * @see JacksonAutoConfiguration
 */
@AutoConfiguration
@ConditionalOnClass(Jackson2ObjectMapperBuilder.class)
public class BoosterJacksonAutoConfiguration {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer customizer(final BoosterJsonProperties properties) {
        return builder -> {
            builder.locale(Locale.CHINA);
            builder.timeZone(TimeZone.getTimeZone(ASIA_SHANGHAI));
            // 输出时间戳
            builder.featuresToEnable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            // 禁用时间输出纳秒
            builder.featuresToDisable(SerializationFeature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS);
            builder.featuresToDisable(DeserializationFeature.READ_DATE_TIMESTAMPS_AS_NANOSECONDS);
            // 空字符串处理
            builder.featuresToEnable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
            // 注解拦截器
            builder.annotationIntrospector(fn -> new BoosterAnnotationIntrospector());
            // BoosterModule
            builder.modulesToInstall(getModules(properties));
        };
    }

    @ConfigurationProperties(prefix = "booster.json")
    @Bean
    public BoosterJsonProperties boosterJsonProperties() {
        return new BoosterJsonProperties();
    }

    private Module[] getModules(final BoosterJsonProperties properties) {
        final var modules = new ArrayList<Module>(3);
        modules.add(new BoosterTimeModule());
        if (properties.getOriginal()) {
            modules.add(new BoosterLongModule());
            modules.add(new BoosterNullValueDeserializerModule());
        } else {
            modules.add(new BoosterNumberModule());
            modules.add(new BoosterNullValueSerializerModule());
            modules.add(new BoosterNullValueDeserializerModule());
        }
        return modules.toArray(Module[]::new);
    }
}
