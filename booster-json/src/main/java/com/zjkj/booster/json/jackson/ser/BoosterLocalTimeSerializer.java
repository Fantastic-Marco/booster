

package com.zjkj.booster.json.jackson.ser;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.type.WritableTypeId;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import com.zjkj.booster.util.Times;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import static com.zjkj.booster.common.constant.DatePatternConstants.NORM_TIME_PATTERN;

/**
 * 修改输出标准的时间戳
 * Serializer for Java 8 temporal {@link LocalTimeSerializer}.
 *
 * @author zhongym
 */
public class BoosterLocalTimeSerializer extends LocalTimeSerializer {

    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern(NORM_TIME_PATTERN);

    public BoosterLocalTimeSerializer() {
        this(null);
    }

    public BoosterLocalTimeSerializer(DateTimeFormatter f) {
        super(f);
    }

    private BoosterLocalTimeSerializer(BoosterLocalTimeSerializer base, Boolean useTimestamp, DateTimeFormatter f) {
        super(base, useTimestamp, null, f);
    }

    @Override
    public void serialize(LocalTime value, JsonGenerator g, SerializerProvider provider) throws IOException {
        if (useTimestamp(provider)) {
            writeTimestamp(value, g);
        } else {
            writeFormatter(value, g);
        }
    }


    @Override
    public void serializeWithType(LocalTime value, JsonGenerator g, SerializerProvider provider,
                                  TypeSerializer typeSer) throws IOException {
        WritableTypeId typeIdDef = typeSer.writeTypePrefix(g,
                typeSer.typeId(value, serializationShape(provider)));
        if (typeIdDef.valueShape == JsonToken.VALUE_NUMBER_INT) {
            writeTimestamp(value, g);
        } else {
            writeFormatter(value, g);

        }
        typeSer.writeTypeSuffix(g, typeIdDef);
    }


    @Override
    protected JsonToken serializationShape(SerializerProvider provider) {
        return useTimestamp(provider) ? JsonToken.VALUE_NUMBER_INT : JsonToken.VALUE_STRING;
    }

    @Override
    protected BoosterLocalTimeSerializer withFormat(Boolean useTimestamp,
                                                    DateTimeFormatter dtf,
                                                    JsonFormat.Shape shape) {
        return new BoosterLocalTimeSerializer(this, useTimestamp, dtf);
    }

    @Override
    protected BoosterLocalTimeSerializer withFeatures(Boolean writeZoneId, Boolean writeNanoseconds) {
        return new BoosterLocalTimeSerializer(this, _useTimestamp, _formatter);
    }

    protected void writeTimestamp(LocalTime value, JsonGenerator g) throws IOException {
        g.writeNumber(Times.toMillis(value));
    }


    protected void writeFormatter(LocalTime value, JsonGenerator g) throws IOException {
        DateTimeFormatter dtf = _formatter;
        if (dtf == null) {
            dtf = DEFAULT_FORMATTER;
        }
        g.writeString(value.format(dtf));
    }
}
