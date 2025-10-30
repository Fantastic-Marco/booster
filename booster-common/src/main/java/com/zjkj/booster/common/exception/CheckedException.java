package com.zjkj.booster.common.exception;

/**
 * <pre>
 * checked异常
 * </pre>
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/15 下午4:34
 */
public class CheckedException extends RuntimeException{
    private static final long serialVersionUID = 1952171724754648658L;

    /**
     * Constructs a new runtime exception with {@code null} as its
     * detail message.  The cause is not initialized, and may subsequently be
     * initialized by a call to {@link #initCause}.
     */
    public CheckedException() {
    }

    public CheckedException(String message) {
        super(message);
    }

    public CheckedException(Throwable cause) {
        super(cause);
    }

    public CheckedException(String message, Throwable cause) {
        super(message, cause);
    }

    public CheckedException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
