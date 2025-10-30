package com.zjkj.booster.logging.trace;

import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.slf4j.MDC;

import java.nio.charset.Charset;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

/**
 * 用于设置链路日志的 trackID
 *
 * @author itfinally
 */
@Slf4j
public final class LogTracker {
    private static final String MD5_ALGORITHM_NAME = "MD5";

    private static final char[] HEX_CHARS =
            {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
    private static final String[] KEYS = new String[]{
            "X-B3-TraceId", "X-B3-ParentSpanId", "X-B3-SpanId"
    };
    private static final MessageDigest MD;


    private LogTracker() {
    }

    public static void setMdc() {
        setTrackSettings(getTrackSettings()) ;
    }

    public static Map<String, String> getTrackSettings() {
        final Map<String, String> settings = new HashMap<>(3);
        Arrays.stream(KEYS).forEach(key -> {
            settings.putIfAbsent("X-B3-TraceId", md5(TraceContext.traceId()));
            settings.putIfAbsent("X-B3-ParentSpanId", md5(TraceContext.segmentId()));
            settings.putIfAbsent("X-B3-SpanId", md5(String.valueOf(TraceContext.spanId())));
        });
        return settings;
    }

    public static void setTrackSettings(Map<String, String> settings) {
        Objects.requireNonNull(settings, "链路日志配置不能为 null");
        settings.forEach(MDC::put);
    }

    private static String md5(final String str) {
        if (Objects.isNull(str) || str.isEmpty()) {
            return str ;
        }
        // 过滤 TID:N/A
        if (str.length() <= 8) {
            return str ;
        }
        if (Objects.isNull(MD)) {
            return str;
        }
        try {
            return new String(encodeHex(MD.digest(str.getBytes(Charset.defaultCharset()))));
        } catch (Exception e) {
            log.warn("md5加密失败\t{}", e.getLocalizedMessage());
            return str;
        }
    }

    static {
        MessageDigest md5;
        try {
            md5 = MessageDigest.getInstance(MD5_ALGORITHM_NAME);
        } catch (NoSuchAlgorithmException e) {
            log.warn("获取MD5实例失败\t{}", e.getLocalizedMessage());
            md5 = null;
        }
        MD = md5;
    }
    private static char[] encodeHex(byte[] bytes) {
        char[] chars = new char[32];
        for (int i = 0; i < chars.length; i = i + 2) {
            byte b = bytes[i / 2];
            chars[i] = HEX_CHARS[(b >>> 0x4) & 0xf];
            chars[i + 1] = HEX_CHARS[b & 0xf];
        }
        return chars;
    }

}
