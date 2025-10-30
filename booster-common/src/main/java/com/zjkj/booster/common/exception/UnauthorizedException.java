package com.zjkj.booster.common.exception;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/9/21 上午11:44
 */
public class UnauthorizedException extends BusinessException {
    private static final long serialVersionUID = -6215844882270728751L;

    public UnauthorizedException() {
    }

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }

    public UnauthorizedException(Throwable cause) {
        super(cause);
    }

    public UnauthorizedException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
