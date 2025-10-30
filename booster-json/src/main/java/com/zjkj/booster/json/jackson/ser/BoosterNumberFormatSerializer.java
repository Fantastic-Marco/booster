package com.zjkj.booster.json.jackson.ser;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.text.DecimalFormat;

/**
 * @author zhongym
 */
public class BoosterNumberFormatSerializer extends StdSerializer<Number> {
    private final DecimalFormat format;

    public BoosterNumberFormatSerializer(String pattern) {
        super(Number.class);
        this.format = new DecimalFormat(pattern);
    }

    @Override
    public void serialize(Number value, JsonGenerator gen, SerializerProvider provider) throws IOException {
        gen.writeString(format.format(value));
    }

}
