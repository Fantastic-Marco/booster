package com.zjkj.booster.common.exception;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/28 下午2:37
 */
public class NoLoginException extends BusinessException {
    public NoLoginException() {
    }

    public NoLoginException(String message) {
        super(message);
    }

    public NoLoginException(String message, Throwable cause) {
        super(message, cause);
    }

    public NoLoginException(Throwable cause) {
        super(cause);
    }

    public NoLoginException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
