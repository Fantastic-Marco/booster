package cn.yibuyun.framework.util;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.zjkj.booster.util.Times;

import java.io.IOException;
import java.util.Objects;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/7/27 下午6:28
 */
@Deprecated
public class Json extends com.zjkj.booster.json.Json{
    @Deprecated
    public static final class LocalDateTime {
        @Deprecated
        public static class Serializer extends JsonSerializer<java.time.LocalDateTime> {
            @Override
            public void serialize(java.time.LocalDateTime value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                gen.writeNumber(Times.toMillis(value));
            }
        }
        @Deprecated
        public static class DeSerializer extends JsonDeserializer<java.time.LocalDateTime> {

            @Override
            public java.time.LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                Number number = p.getNumberValue();
                return Objects.isNull(number) ? null : Times.toLocalDateTime(number.longValue());
            }
        }
    }
    @Deprecated
    public static final class LocalDate {
        @Deprecated
        public static class Serializer extends JsonSerializer<java.time.LocalDate> {
            @Override
            public void serialize(java.time.LocalDate value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                gen.writeNumber(Times.toMillis(value));
            }
        }
        @Deprecated
        public static class DeSerializer extends JsonDeserializer<java.time.LocalDate> {

            @Override
            public java.time.LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                Number number = p.getNumberValue();
                return Objects.isNull(number) ? null : Times.toLocalDate(number.longValue());
            }
        }
    }
    @Deprecated
    public static final class LocalTime {
        @Deprecated
        public static class Serializer extends JsonSerializer<java.time.LocalTime> {
            @Override
            public void serialize(java.time.LocalTime value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
                gen.writeNumber(Times.toMillis(value));
            }
        }
        @Deprecated
        public static class DeSerializer extends JsonDeserializer<java.time.LocalTime> {

            @Override
            public java.time.LocalTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                Number number = p.getNumberValue();
                return Objects.isNull(number) ? null : Times.toLocalTime(number.longValue());
            }
        }
    }
}
