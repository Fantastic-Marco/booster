package com.zjkj.booster.json.jackson.deser;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.datatype.jsr310.deser.JSR310DateTimeDeserializerBase;
import com.zjkj.booster.util.Strings;
import com.zjkj.booster.util.Times;

import java.io.IOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.zjkj.booster.common.constant.DatePatternConstants.NORM_DATE_PATTERN;

/**
 * @author zhongym
 */
public class BoosterLocalDateDeserializer extends JSR310DateTimeDeserializerBase<LocalDate> {
    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern(NORM_DATE_PATTERN);
    private final boolean isJsonFormat;

    public BoosterLocalDateDeserializer() {
        this(DEFAULT_FORMATTER);
    }

    public BoosterLocalDateDeserializer(DateTimeFormatter formatter) {
        this(formatter, false);
    }

    public BoosterLocalDateDeserializer(DateTimeFormatter formatter, boolean isJsonFormat) {
        super(LocalDate.class, formatter);
        this.isJsonFormat = isJsonFormat;
    }

    /**
     * Since 2.10
     */
    protected BoosterLocalDateDeserializer(BoosterLocalDateDeserializer base, Boolean leniency) {
        super(base, leniency);
        this.isJsonFormat = base.isJsonFormat;
    }

    @Override
    protected BoosterLocalDateDeserializer withDateFormat(DateTimeFormatter formatter) {
        return new BoosterLocalDateDeserializer(formatter, true);
    }

    @Override
    protected BoosterLocalDateDeserializer withLeniency(Boolean leniency) {
        return new BoosterLocalDateDeserializer(this, leniency);
    }

    @Override
    protected BoosterLocalDateDeserializer withShape(JsonFormat.Shape shape) {
        return this;
    }

    @Override
    public LocalDate deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String dateTimeText = parser.getValueAsString().trim();
        if (Strings.isBlank(dateTimeText)) {
            return null;
        }
        try {
            // 使用@JsonFormat注解
            if (isJsonFormat) {
                return LocalDate.parse(dateTimeText, _formatter);
            }
            // 时间戳
            Long timestamp = parseLong(dateTimeText);
            if (timestamp != null) {
                return Times.toLocalDate(timestamp);
            }
            // 默认日期格式
            return LocalDate.parse(dateTimeText, _formatter);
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
