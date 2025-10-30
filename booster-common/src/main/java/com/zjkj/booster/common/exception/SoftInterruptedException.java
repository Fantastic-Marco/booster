package com.zjkj.booster.common.exception;

import com.zjkj.booster.common.protocol.ResponseCode;

/**
 * @author zhongym
 */
public class SoftInterruptedException extends ResponseCodeException {
    public SoftInterruptedException(ResponseCode errorCode) {
        super(errorCode);
    }

    public SoftInterruptedException(String code, String message) {
        super(code, message);
    }

    public SoftInterruptedException(String message) {
        super(message);
    }

    public SoftInterruptedException(Throwable ex) {
        super(ex);
    }

    public SoftInterruptedException(ResponseCode errorCode, String message) {
        super(errorCode, message);
    }
}
