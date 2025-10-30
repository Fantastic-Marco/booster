package com.zjkj.booster.data.mybatis.exception;

/**
 * @author zhongymym
 */
public class DataPermissionException extends RuntimeException {
    public DataPermissionException(String message) {
        super(message);
    }

    public DataPermissionException(String message, Exception e) {
        super(message, e);
    }

    public DataPermissionException(Throwable e) {
        super(e);
    }
}
