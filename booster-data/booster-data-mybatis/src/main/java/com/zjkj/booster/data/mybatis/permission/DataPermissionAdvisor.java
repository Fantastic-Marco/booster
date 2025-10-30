package com.zjkj.booster.data.mybatis.permission;

import com.zjkj.booster.data.mybatis.annotation.DataPermission;
import com.zjkj.booster.data.mybatis.config.TableProperties;
import org.aopalliance.aop.Advice;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.aop.ClassFilter;
import org.springframework.aop.MethodMatcher;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractPointcutAdvisor;
import org.springframework.aop.support.ComposablePointcut;
import org.springframework.aop.support.annotation.AnnotationClassFilter;
import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;
import org.springframework.aop.support.annotation.AnnotationMethodMatcher;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhongym
 */
public class DataPermissionAdvisor extends AbstractPointcutAdvisor {

    @Override
    public Pointcut getPointcut() {
        Pointcut cpc = new AnnotationMatchingPointcut(DataPermission.class, true);
        Pointcut mpc = new AnnotationMatchingPointcut(null, DataPermission.class, true);
        return new ComposablePointcut(cpc).union(mpc);
    }

    @Override
    public Advice getAdvice() {
        return new DataPermissionMethodInterceptor();
    }

    public static class DataPermissionMethodInterceptor implements MethodInterceptor {
        @Override
        public Object invoke(MethodInvocation invocation) throws Throwable {
            DataPermission annotation = invocation.getMethod().getAnnotation(DataPermission.class);
            if (annotation == null) {
                annotation = invocation.getThis().getClass().getAnnotation(DataPermission.class);
            }
            boolean enable = annotation.enable();
            List<TableProperties> tables = Arrays.stream(annotation.tables())
                    .map(it -> new TableProperties(it.value(), it.column()))
                    .collect(Collectors.toList());
            return DataPermissionContext.invokeWithinDataPermission(enable, tables, invocation::proceed);
        }
    }
}
