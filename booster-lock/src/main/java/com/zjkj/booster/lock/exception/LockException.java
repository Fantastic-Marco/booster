package com.zjkj.booster.lock.exception;

import com.zjkj.booster.common.exception.BusinessException;

/**
 * @author zhongym
 */
public class LockException extends BusinessException {

    public LockException(String message) {
        super(message);
    }

    public LockException(String message, Throwable cause) {
        super(message, cause);
    }
}
