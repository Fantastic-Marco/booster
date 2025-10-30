package com.zjkj.booster.messaging.domain;

import org.springframework.util.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:07
 */
public class Address {
    /**
     * Use this value in {@code RabbitTemplate#setReplyAddress(String)} to explicitly
     * indicate that direct reply-to is to be used.
     */
    public static final String AMQ_RABBITMQ_REPLY_TO = "amq.rabbitmq.reply-to";

    private static final Pattern ADDRESS_PATTERN = Pattern.compile("^(?:.*://)?([^/]*)/?(.*)$");

    private final String exchangeName;

    private final String routingKey;

    /**
     * Create an Address instance from a structured String with the form
     *
     * <pre class="code">
     * (exchange)/(routingKey)
     * </pre>
     * .
     * @param address a structured string.
     */
    public Address(String address) {
        if (!StringUtils.hasText(address)) {
            this.exchangeName = "";
            this.routingKey = "";
        }
        else if (address.startsWith(AMQ_RABBITMQ_REPLY_TO)) {
            this.routingKey = address;
            this.exchangeName = "";
        }
        else if (address.lastIndexOf('/') <= 0) {
            this.routingKey = address.replaceFirst("/", "");
            this.exchangeName = "";
        }
        else {
            Matcher matcher = ADDRESS_PATTERN.matcher(address);
            boolean matchFound = matcher.find();
            if (matchFound) {
                this.exchangeName = matcher.group(1);
                this.routingKey = matcher.group(2);
            }
            else {
                this.exchangeName = "";
                this.routingKey = address;
            }
        }
    }

    /***
     * Create an Address given the exchange name and routing key.
     * This will set the exchange type, name and the routing key explicitly.
     * @param exchangeName The exchange name.
     * @param routingKey The routing key.
     */
    public Address(String exchangeName, String routingKey) {
        this.exchangeName = exchangeName;
        this.routingKey = routingKey;
    }

    public String getExchangeName() {
        return this.exchangeName;
    }

    public String getRoutingKey() {
        return this.routingKey;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Address address = (Address) o;

        return !(this.exchangeName != null
                ? !this.exchangeName.equals(address.exchangeName)
                : address.exchangeName != null)
                && !(this.routingKey != null
                ? !this.routingKey.equals(address.routingKey)
                : address.routingKey != null);
    }

    @Override
    public int hashCode() {
        int result = this.exchangeName != null ? this.exchangeName.hashCode() : 0;
        int prime = 31; // NOSONAR magic #
        result = prime * result + (this.routingKey != null ? this.routingKey.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(this.exchangeName).append('/');
        if (StringUtils.hasText(this.routingKey)) {
            sb.append(this.routingKey);
        }
        return sb.toString();
    }
}
