package com.zjkj.booster.web.exception;

import com.zjkj.booster.common.exception.DataResponseException;
import com.zjkj.booster.common.exception.ResponseCodeException;
import com.zjkj.booster.common.protocol.DataResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedRuntimeException;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * <pre>
 *     统一异常处理
 * </pre>
 *
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/28 下午3:16
 */
@RestControllerAdvice
@Slf4j(topic = "booster-global-exception-handler")
public class BoosterGlobalExceptionHandler extends AbstractGlobalExceptionHandler {

    @ExceptionHandler(value = ResponseCodeException.class)
    public DataResponse<String> responseCodeException(ResponseCodeException e) {
        log.error("状态码异常:{}", e.getMessage(), e);
        return DataResponse.failed(e.getErrorCode(), e.getMessage());
    }

    @ExceptionHandler(value = DataResponseException.class)
    public DataResponse<?> dataResponseException(DataResponseException e) {
        log.error("DataResponseException:{}", e.getMessage(), e);
        return e.getDataResponse();
    }

}
