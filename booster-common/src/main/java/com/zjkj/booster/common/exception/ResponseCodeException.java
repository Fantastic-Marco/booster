package com.zjkj.booster.common.exception;

import com.zjkj.booster.common.protocol.ResponseCode;
import lombok.Getter;

/**
 * 替换framework：SoftInterruptedException
 *
 * @author zhongym
 */
public class ResponseCodeException extends BusinessException {

    @Getter
    private final ResponseCode errorCode;

    public ResponseCodeException(ResponseCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public ResponseCodeException(String code, String message) {
        this(new ResponseCode.Default(code, message));
    }

    public ResponseCodeException(String message) {
        super(message);
        this.errorCode = new ResponseCode.UnprocessableErrorCode(message);
    }

    public ResponseCodeException(Throwable ex) {
        super(ex);
        this.errorCode = new ResponseCode.UnprocessableErrorCode(ex.getMessage());
    }

    public ResponseCodeException(ResponseCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }


}
