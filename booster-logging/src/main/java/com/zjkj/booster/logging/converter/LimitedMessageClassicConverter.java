package com.zjkj.booster.logging.converter;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import com.zjkj.booster.logging.trace.LogTracker;

/**
 * 限制日志输出字数, 避免大量日志数据进行文件写操作
 * <pre>
 *     默认是8192,如果需要调整长度,只需要在各自服务的配置文件一下的KEY
 *     logging.outputLen=2048
 * </pre>
 *
 * @author itfinally
 */
public final class LimitedMessageClassicConverter extends ClassicConverter {
    /**
     * 默认是8192
     */
    private static final int MAX_OUTPUT_STRING_LENGTH = 8192;

    private int outputLen;

    @Override
    public String convert(ILoggingEvent event) {
        LogTracker.setMdc();
        String message = event.getFormattedMessage();
        return message.length() > this.getOutputLen()
                ? message.substring(0, this.getOutputLen()) + "..."
                : message;
    }

    public void setOutputLen(int outputLen) {
        this.outputLen = outputLen;
    }

    public int getOutputLen() {
        // 如果需要每次刷新的话,就不做任何判断,每次都直接从配置获取
        if (0 == outputLen) {
            outputLen = this.getOutputLenProperty();
        }
        return outputLen > 0 ? outputLen : MAX_OUTPUT_STRING_LENGTH;
    }

    /**
     * 获取配置
     * <pre>
     *     注意这里有加载配置的先后顺序问题,在log配置文件加载的时候,
     * </pre>
     *
     * @return 配置
     */
    private int getOutputLenProperty() {
        String loggingOutputLen = getContext().getProperty("loggingOutputLen");
        if (loggingOutputLen != null) {
            return Integer.parseInt(loggingOutputLen);
        }
        return 0;
    }
}
