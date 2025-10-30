package com.zjkj.booster.common.exception;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/9/20 下午4:28
 */
public class ForbiddenException extends BusinessException {
    private static final long serialVersionUID = 5022133242565461404L;

    public ForbiddenException() {
    }

    public ForbiddenException(String message) {
        super(message);
    }

    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }

    public ForbiddenException(Throwable cause) {
        super(cause);
    }

    public ForbiddenException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
