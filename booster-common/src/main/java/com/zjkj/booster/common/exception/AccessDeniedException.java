package com.zjkj.booster.common.exception;

/**
 * @author zhongym
 */
public class AccessDeniedException extends BusinessException {
    public AccessDeniedException(String msg) {
        super(msg);
    }

    public AccessDeniedException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
