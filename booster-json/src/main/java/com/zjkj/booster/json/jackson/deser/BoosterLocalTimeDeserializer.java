package com.zjkj.booster.json.jackson.deser;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.datatype.jsr310.deser.JSR310DateTimeDeserializerBase;
import com.zjkj.booster.util.Strings;
import com.zjkj.booster.util.Times;

import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import static com.zjkj.booster.common.constant.DatePatternConstants.NORM_TIME_PATTERN;

/**
 * @author zhongym
 */
public class BoosterLocalTimeDeserializer extends JSR310DateTimeDeserializerBase<LocalTime> {
    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern(NORM_TIME_PATTERN);
    private final boolean isJsonFormat;

    public BoosterLocalTimeDeserializer() {
        this(DEFAULT_FORMATTER);
    }

    public BoosterLocalTimeDeserializer(DateTimeFormatter formatter) {
        this(formatter, false);
    }

    public BoosterLocalTimeDeserializer(DateTimeFormatter formatter, boolean isJsonFormat) {
        super(LocalTime.class, formatter);
        this.isJsonFormat = isJsonFormat;
    }

    /**
     * Since 2.10
     */
    protected BoosterLocalTimeDeserializer(BoosterLocalTimeDeserializer base, Boolean leniency) {
        super(base, leniency);
        this.isJsonFormat = base.isJsonFormat;
    }

    @Override
    protected BoosterLocalTimeDeserializer withDateFormat(DateTimeFormatter formatter) {
        return new BoosterLocalTimeDeserializer(formatter, true);
    }

    @Override
    protected BoosterLocalTimeDeserializer withLeniency(Boolean leniency) {
        return new BoosterLocalTimeDeserializer(this, leniency);
    }

    @Override
    protected BoosterLocalTimeDeserializer withShape(JsonFormat.Shape shape) {
        return this;
    }

    @Override
    public LocalTime deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String dateTimeText = parser.getValueAsString().trim();
        if (Strings.isBlank(dateTimeText)) {
            return null;
        }
        try {
            // 使用@JsonFormat注解
            if (isJsonFormat) {
                return LocalTime.parse(dateTimeText, _formatter);
            }
            // 时间戳
            Long timestamp = parseLong(dateTimeText);
            if (timestamp != null) {
                return Times.toLocalTime(timestamp);
            }
            // 默认日期格式
            return LocalTime.parse(dateTimeText, _formatter);
        } catch (DateTimeException e) {
            return _handleDateTimeException(context, e, dateTimeText);
        }
    }

    private Long parseLong(String dateTimeText) {
        try {
            return Long.parseLong(dateTimeText);
        } catch (Exception e) {
            return null;
        }
    }
}
