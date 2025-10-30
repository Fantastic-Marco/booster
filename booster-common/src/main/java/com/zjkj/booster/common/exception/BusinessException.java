package com.zjkj.booster.common.exception;

/**
 * <pre>
 *     业务基础异常
 *     所有的业务异常请继承该类
 * </pre>
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/28 上午11:32
 */
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 6411078029246086198L;

    public BusinessException() {
    }

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }

    public BusinessException(Throwable cause) {
        super(cause);
    }

    public BusinessException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }


}
