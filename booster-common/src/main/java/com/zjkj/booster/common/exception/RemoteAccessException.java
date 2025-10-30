package com.zjkj.booster.common.exception;

import com.zjkj.booster.common.protocol.ResponseCode;

/**
 * 远程访问异常
 *
 * @author zhongym
 */
public class RemoteAccessException extends ResponseCodeException {

    public RemoteAccessException(ResponseCode errorCode) {
        super(errorCode);
    }

    public RemoteAccessException(String code, String message) {
        super(code, message);
    }

    public RemoteAccessException(Throwable cause) {
        super(cause);
    }
}
