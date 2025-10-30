

package com.zjkj.booster.json.jackson.ser;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.type.WritableTypeId;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.zjkj.booster.util.Times;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.zjkj.booster.common.constant.DatePatternConstants.NORM_DATE_PATTERN;

/**
 * 修改输出标准的时间戳
 * Serializer for Java 8 temporal {@link LocalDateSerializer}.
 *
 * @author zhongym
 */
public class BoosterLocalDateSerializer extends LocalDateSerializer {

    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern(NORM_DATE_PATTERN);

    public BoosterLocalDateSerializer() {
        this(null);
    }

    public BoosterLocalDateSerializer(DateTimeFormatter f) {
        super(f);
    }

    private BoosterLocalDateSerializer(BoosterLocalDateSerializer base, Boolean useTimestamp, DateTimeFormatter f, JsonFormat.Shape shape) {
        super(base, useTimestamp, f, shape);
    }

    @Override
    public void serialize(LocalDate value, JsonGenerator g, SerializerProvider provider) throws IOException {
        if (useTimestamp(provider)) {
            writeTimestamp(value, g);
        } else {
            writeFormatter(value, g);
        }
    }


    @Override
    public void serializeWithType(LocalDate value, JsonGenerator g, SerializerProvider provider,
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
    protected BoosterLocalDateSerializer withFormat(Boolean useTimestamp,
                                                    DateTimeFormatter dtf,
                                                    JsonFormat.Shape shape) {
        return new BoosterLocalDateSerializer(this, useTimestamp, dtf, shape);
    }

    protected void writeTimestamp(LocalDate value, JsonGenerator g) throws IOException {
        g.writeNumber(Times.toMillis(value));
    }


    protected void writeFormatter(LocalDate value, JsonGenerator g) throws IOException {
        DateTimeFormatter dtf = _formatter;
        if (dtf == null) {
            dtf = DEFAULT_FORMATTER;
        }
        g.writeString(value.format(dtf));
    }
}
