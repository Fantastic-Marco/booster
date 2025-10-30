package com.zjkj.booster.web.exception;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.zjkj.booster.common.enums.NetworkCode;
import com.zjkj.booster.common.exception.AccessDeniedException;
import com.zjkj.booster.common.exception.BusinessException;
import com.zjkj.booster.common.exception.NoLoginException;
import com.zjkj.booster.common.protocol.DataResponse;
import com.zjkj.booster.json.Json;
import com.zjkj.booster.logging.trace.LogTracker;
import com.zjkj.booster.util.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedRuntimeException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.ClassUtils;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Path;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Set;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/28 上午11:59
 */
@Slf4j(topic = "global-exception-handler")
public class AbstractGlobalExceptionHandler {
    private final static String DATA_ACCESS = "org.springframework.dao.DataAccessException";


    /**
     * 异常处理程序
     * 顶级的Exception 如果没有捕获到具体的异常 会由此异常处理器处理
     *
     * @param e Exception
     * @return Exception
     */
    @ExceptionHandler(value = Exception.class)
    public DataResponse<String> exceptionHandler(Exception e) {
        log.error("服务异常处理{}", e.getMessage(), e);
        return DataResponse.failed(transMessage(e.getMessage()));
    }

    /**
     * 方法参数不是有效的异常处理程序
     *
     * @param e e
     * @return {@link DataResponse <String>}
     */
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public DataResponse<String> methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException e, HttpServletRequest req) {
        log.warn("MethodArgumentNotValidException: params={}, uri={}", Json.serialize(e.getBindingResult().getTarget()), req.getRequestURI(), e);
        BindingResult bindingResult = e.getBindingResult();
        StringBuilder errorMessage = new StringBuilder();
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            errorMessage.append(fieldError.getDefaultMessage()).append(",");
        }
        return this.failed(NetworkCode.BAD_REQUEST, Strings.removeEnd(errorMessage.toString(), ","));
    }

    /**
     * 数据绑定异常处理程序
     *
     * @param e e
     * @return {@link DataResponse <String>}
     */
    @ExceptionHandler(value = BindException.class)
    public DataResponse<String> bindExceptionHandler(BindException e, HttpServletRequest req) {
        log.warn("bindExceptionHandler: params={}, uri={}", Json.serialize(e.getBindingResult().getTarget()), req.getRequestURI(), e);
        BindingResult bindingResult = e.getBindingResult();
        StringBuilder errorMessage = new StringBuilder();
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            errorMessage.append(fieldError.getDefaultMessage()).append(",");
        }
        return this.failed(NetworkCode.BAD_REQUEST, Strings.removeEnd(errorMessage.toString(), ","));
    }

    /**
     * 无效的格式异常处理程序
     *
     * @param e e
     * @return {@link DataResponse <String>}
     */
    @ExceptionHandler(value = HttpMessageNotReadableException.class)
    public DataResponse<String> httpMessageNotReadableExceptionHandler(HttpMessageNotReadableException e) {
        log.warn("HttpMessageNotReadableException:" + e.getMessage(), e);
        return this.failed(NetworkCode.BAD_REQUEST, "数据参数不正确");
    }

    /**
     * 无效的格式异常处理程序
     *
     * @param e e
     * @return {@link DataResponse <String>}
     */
    @ExceptionHandler(value = InvalidFormatException.class)
    public DataResponse<String> invalidFormatExceptionHandler(InvalidFormatException e) {
        log.warn("InvalidFormatException:" + e.getMessage(), e);
        return this.failed(NetworkCode.BAD_REQUEST, "数据参数不正确");
    }

    /**
     * 统一处理请求参数校验(普通传参)
     *
     * @param e ConstraintViolationException
     * @return {@link DataResponse <String>}
     */
    @ExceptionHandler(value = ConstraintViolationException.class)
    public DataResponse<String> handleConstraintViolationException(ConstraintViolationException e) {
        log.warn("ConstraintViolationException:" + e.getMessage(), e);
        StringBuilder message = new StringBuilder();
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        for (ConstraintViolation<?> violation : violations) {
            Path path = violation.getPropertyPath();
            String[] pathArr = StrUtil.splitToArray(path.toString(), ".");
            message.append(pathArr[1]).append(violation.getMessage()).append(",");
        }
        message = new StringBuilder(message.substring(0, message.length() - 1));
        return this.failed(NetworkCode.BAD_REQUEST, Strings.removeEnd(message.toString(), ","));
    }


    /**
     * Exception
     *
     * @param e Exception
     * @return Exception
     */
    @ExceptionHandler(value = IllegalArgumentException.class)
    public DataResponse<String> illegalArgumentExceptionHandle(IllegalArgumentException e) {
        log.error("业务异常:{}", e.getMessage(), e);
        return DataResponse.failed(e.getMessage());
    }


    /**
     * sql约束异常
     *
     * @param e Exception
     * @return Exception
     */
    @ExceptionHandler(value = SQLIntegrityConstraintViolationException.class)
    public DataResponse<String> sQLIntegrityConstraintViolationExceptionHandler(SQLIntegrityConstraintViolationException e) {
        log.warn("数据库校验异常:{}", e.getMessage(), e);
        return DataResponse.failed(transMessage(e.getMessage()));
    }

    /**
     * Exception
     *
     * @param e Exception
     * @return Exception
     */
    @ExceptionHandler(value = NumberFormatException.class)
    public DataResponse<String> numberFormatExceptionHandler(NumberFormatException e) {
        log.warn("NumberFormatException：{}", e.getMessage(), e);
        return DataResponse.failed("数据转换异常请检查输入参数".concat(transMessage(e.getMessage())));
    }


    /**
     * Exception
     *
     * @param e Exception
     * @return Exception
     */
    @ExceptionHandler(value = BusinessException.class)
    public DataResponse<String> businessException(BusinessException e) {
        log.warn("businessException：{}", e.getMessage(), e);
        return DataResponse.failed(transMessage(e.getMessage()));
    }

    /**
     * 未登录自定义401状态码
     *
     * @param e Exception
     * @return Exception
     */
    @ExceptionHandler(value = NoLoginException.class)
    public DataResponse<String> noLoginException(NoLoginException e) {
        log.warn("NoLoginException：{}", e.getMessage(), e);
        return this.failed(NetworkCode.UNAUTHORIZED, transMessage(e.getMessage()));
    }

    /**
     * 接口未授权
     *
     * @param e Exception
     * @return Exception
     */
    @ExceptionHandler(value = AccessDeniedException.class)
    public DataResponse<String> accessDeniedException(AccessDeniedException e) {
        log.warn("AccessDeniedException：{}", e.getMessage(), e);
        return this.failed(NetworkCode.FORBIDDEN, transMessage(e.getMessage()));
    }

    /**
     * Exception
     *
     * @param e Exception
     * @return Exception
     */
    @ExceptionHandler(value = org.springframework.web.HttpRequestMethodNotSupportedException.class)
    public DataResponse<String> exceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException e) {
        log.warn("HttpRequestMethodNotSupportedException：{}", e.getMessage(), e);
        return DataResponse.failed(transMessage(e.getMessage()));
    }

    /**
     * Exception
     *
     * @param e Exception
     * @return Exception
     */
    @ExceptionHandler(value = JsonProcessingException.class)
    public DataResponse<String> exceptionHandler(JsonProcessingException e) {
        log.warn("JsonProcessingException：{}", e.getMessage(), e);
        return DataResponse.failed(transMessage(e.getMessage()));
    }

    /**
     * NestedRuntimeException异常处理程序
     *
     * @param e
     * @return {@link DataResponse <String>}
     */
    @ExceptionHandler(value = NestedRuntimeException.class)
    public DataResponse<String> dataAccessExceptionHandler(NestedRuntimeException e) {
        try {
            final var klass = ClassUtils.forName(DATA_ACCESS, this.getClass().getClassLoader());
            if (ClassUtils.isAssignable(klass, e.getClass())) {
                log.error("SQL异常:{}", e.getMessage(), e);
                return DataResponse.failed(transMessage(null));
            }
        } catch (ClassNotFoundException ignored) {
        }

        log.error("nested异常:{}", e.getMessage(), e);
        return DataResponse.failed(transMessage(e.getMessage()));
    }

    protected String transMessage(String message) {
        String trackId = LogTracker.getTrackSettings().getOrDefault("X-B3-TraceId", "暂无错误码");
        return StrUtil.isNotBlank(message) ? message + "(" + trackId + ")" : "服务异常-稍后再试:错误id:".concat(trackId);
    }

    protected DataResponse<String> failed(final NetworkCode networkCode, final String message) {
        return DataResponse.of(null, networkCode.getCode(), message);
    }
}
