package com.zjkj.booster.owl.aspect;

import com.zjkj.booster.owl.catcher.ExceptionCatcher;
import com.zjkj.booster.owl.domain.GenericExceptionMessage;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;


/**
 * 服务异常切面
 *
 * @author qinkangdeid
 * @date 2021/12/11
 */
@Slf4j
@AllArgsConstructor
@Aspect
public class ServiceExceptionAspect {

    private final ExceptionCatcher exceptionCatcher;

    /**
     * 切入点配置
     */
    @Pointcut("@within(org.springframework.web.bind.annotation.RestController)")
    public void restControllerPointCut() {
    }

    /**
     * 切点方法执行异常调用
     *
     * @param joinPoint {@link JoinPoint}
     * @param e         {@link Exception}
     */
    @AfterThrowing(value = "restControllerPointCut()", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Exception e) {
        exceptionCatcher.report(new GenericExceptionMessage(joinPoint, e, getRequest()));
    }

    public static HttpServletRequest getRequest() {
        return ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
    }
}
