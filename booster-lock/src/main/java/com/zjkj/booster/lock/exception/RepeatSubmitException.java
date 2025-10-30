package com.zjkj.booster.lock.exception;

import com.zjkj.booster.common.exception.BusinessException;


/**
 * @author zhongym
 */
public class RepeatSubmitException extends BusinessException {

	public RepeatSubmitException() {
		super();
	}

	public RepeatSubmitException(String message) {
		super(message);
	}

	public RepeatSubmitException(String message, Throwable cause) {
		super(message, cause);
	}

	public RepeatSubmitException(Throwable cause) {
		super(cause);
	}

	protected RepeatSubmitException(String message, Throwable cause, boolean enableSuppression,
									boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

}
