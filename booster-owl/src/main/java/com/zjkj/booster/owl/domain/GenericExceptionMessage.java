package com.zjkj.booster.owl.domain;

import com.zjkj.booster.owl.datacarrier.ExceptionMessageEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.aspectj.lang.JoinPoint;

import javax.servlet.http.HttpServletRequest;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 上午11:52
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GenericExceptionMessage extends AbstractExceptionEvent implements ExceptionMessageEvent {
    private final JoinPoint joinPoint;
    private final Exception exception;
    private final HttpServletRequest request ;
    @Override
    public GenericExceptionMessage source() {
        return this;
    }
}
