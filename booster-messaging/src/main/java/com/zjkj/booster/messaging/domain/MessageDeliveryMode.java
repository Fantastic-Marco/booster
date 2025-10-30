package com.zjkj.booster.messaging.domain;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:11
 */
public enum MessageDeliveryMode {
    /**
     * Non persistent.
     */
    NON_PERSISTENT,

    /**
     * Persistent.
     */
    PERSISTENT;

    public static int toInt(MessageDeliveryMode mode) {
        switch (mode) {
            case NON_PERSISTENT:
                return 1;
            case PERSISTENT:
                return 2;
            default:
                return -1;
        }
    }

    public static MessageDeliveryMode fromInt(int modeAsNumber) {
        switch (modeAsNumber) {
            case 1:
                return NON_PERSISTENT;
            case 2:
                return PERSISTENT;
            default:
                return null;
        }
    }
}
