package cn.yibuyun.framework.exception;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/9/8 下午12:21
 */
@Deprecated
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 5727460998037913456L;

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