package com.zjkj.booster.messaging.domain;

import org.springframework.util.Assert;

import java.io.Serializable;
import java.nio.charset.Charset;
import java.util.Arrays;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:05
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 4514055401330267908L;
    private static final String DEFAULT_ENCODING = Charset.defaultCharset().name();

    private static final int DEFAULT_MAX_BODY_LENGTH = 50;

    private static String bodyEncoding = DEFAULT_ENCODING;

    private static int maxBodyLength = DEFAULT_MAX_BODY_LENGTH;

    private final MessageProperties messageProperties;

    private final byte[] body;

    /**
     * Construct an instance with the provided body and default {@link MessageProperties}.
     * @param body the body.
     * @since 2.2.17
     */
    public Message(byte[] body) {
        this(body, new MessageProperties());
    }

    /**
     * Construct an instance with the provided body and properties.
     * @param body the body.
     * @param messageProperties the properties.
     */
    public Message(byte[] body, MessageProperties messageProperties) { //NOSONAR
        Assert.notNull(body, "'body' cannot be null");
        Assert.notNull(messageProperties, "'messageProperties' cannot be null");
        this.body = body; //NOSONAR
        this.messageProperties = messageProperties;
    }

    /**
     * No longer used.
     * @param patterns the patterns.
     * @since 1.5.7
     * @deprecated toString() no longer deserializes the body.
     */
    @Deprecated
    public static void addAllowedListPatterns(String... patterns) {
    }

    /**
     * Set the encoding to use in {@link #toString()} when converting the body if
     * there is no {@link MessageProperties#getContentEncoding() contentEncoding} message property present.
     * @param encoding the encoding to use.
     * @since 2.2.4
     */
    public static void setDefaultEncoding(String encoding) {
        Assert.notNull(encoding, "'encoding' cannot be null");
        bodyEncoding = encoding;
    }

    /**
     * Set the maximum length of a test message body to render as a String in
     * {@link #toString()}. Default 50.
     * @param length the length to render.
     * @since 2.2.20
     */
    public static void setMaxBodyLength(int length) {
        maxBodyLength = length;
    }

    public byte[] getBody() {
        return this.body; //NOSONAR
    }

    public MessageProperties getMessageProperties() {
        return this.messageProperties;
    }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        buffer.append("(");
        buffer.append("Body:'").append(this.getBodyContentAsString()).append("'");
        buffer.append(" ").append(this.messageProperties.toString());
        buffer.append(")");
        return buffer.toString();
    }

    private String getBodyContentAsString() {
        try {
            String contentType = this.messageProperties.getContentType();
            if (MessageProperties.CONTENT_TYPE_SERIALIZED_OBJECT.equals(contentType)) {
                return "[serialized object]";
            }
            String encoding = encoding();
            if (this.body.length <= maxBodyLength // NOSONAR
                    && (MessageProperties.CONTENT_TYPE_TEXT_PLAIN.equals(contentType)
                    || MessageProperties.CONTENT_TYPE_JSON.equals(contentType)
                    || MessageProperties.CONTENT_TYPE_JSON_ALT.equals(contentType)
                    || MessageProperties.CONTENT_TYPE_XML.equals(contentType))) {
                return new String(this.body, encoding);
            }
        }
        catch (Exception e) {
            // ignore
        }
        // Comes out as '[B@....b' (so harmless)
        return this.body.toString() + "(byte[" + this.body.length + "])"; //NOSONAR
    }

    private String encoding() {
        String encoding = this.messageProperties.getContentEncoding();
        if (encoding == null) {
            encoding = bodyEncoding;
        }
        return encoding;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + Arrays.hashCode(this.body);
        result = prime * result + ((this.messageProperties == null) ? 0 : this.messageProperties.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Message other = (Message) obj;
        if (!Arrays.equals(this.body, other.body)) {
            return false;
        }
        if (this.messageProperties == null) {
            if (other.messageProperties != null) {
                return false;
            }
        }
        else if (!this.messageProperties.equals(other.messageProperties)) {
            return false;
        }
        return true;
    }
}
