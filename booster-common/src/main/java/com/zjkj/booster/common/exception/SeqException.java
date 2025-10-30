package com.zjkj.booster.common.exception;

/**
 * <pre>
 *     序列号生成异常
 * </pre>
 *
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/22 上午11:40
 */
public class SeqException extends RuntimeException {


    private static final long serialVersionUID = -3797114611277622993L;

    public SeqException(String message) {
        super(message);
    }

    public SeqException(Throwable cause) {
        super(cause);
    }

}

