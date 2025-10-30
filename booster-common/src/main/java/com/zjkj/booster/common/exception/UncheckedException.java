package com.zjkj.booster.common.exception;

/**
 * 仅用于包装 Exception 这类受检异常
 *
 * @author itfinally
 */
public class UncheckedException extends RuntimeException {
    public UncheckedException() {
    }

    public UncheckedException(String message) {
        super(message);
    }

    public UncheckedException(String message, Throwable cause) {
        super(message, cause);
    }

    public UncheckedException(Throwable cause) {
        super(cause);
    }

    public UncheckedException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
