package com.zjkj.booster.lock.resolver;


import com.zjkj.booster.common.tenant.TenantContextHolder;
import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.common.user.UserContentHolder;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.LocalVariableTableParameterNameDiscoverer;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 默认key 抽取， 优先根据 spel 处理
 *
 * @author booster
 */
public class ExpressionKeyResolver implements KeyResolver {

    private static final SpelExpressionParser PARSER = new SpelExpressionParser();

    private static final LocalVariableTableParameterNameDiscoverer DISCOVERER = new LocalVariableTableParameterNameDiscoverer();

    @Override
    public String resolver(List<String> keys, JoinPoint point) {
        Method method = getMethod(point);
        Object[] arguments = point.getArgs();
        String[] paramNames = DISCOVERER.getParameterNames(method);


        StandardEvaluationContext context = new StandardEvaluationContext();
        // 添加root对象
        context.setVariable("target", point.getThis());
        context.setVariable("method", method);

        // 添加方法参数
        if (paramNames != null && paramNames.length > 0) {
            for (int len = 0; len < paramNames.length; len++) {
                context.setVariable(paramNames[len], arguments[len]);
            }
        }

        // 添加当前登录对象
        UserContent currentUser = UserContentHolder.get();
        Long currentUserId = Optional.ofNullable(currentUser)
                .map(UserContent::getCurrentUserId)
                .orElse(null);
        context.setVariable("currentUserId", currentUserId);

        // 租户id
        Long tenantId = Optional.ofNullable(currentUser)
                .map(UserContent::getTenantId)
                .orElse(TenantContextHolder.getTenantId());
        context.setVariable("tenantId", tenantId);

        // 解释并拼接key
        String resultKey = keys.stream()
                .map(key -> parser(key, context))
                .collect(Collectors.joining(DELIMITER));

        // 最后回调处理
        return this.key(resultKey);
    }

    /**
     * 子类可覆写做特殊处理
     *
     * @param key 解释并拼接后的key
     * @return
     */
    protected String key(String key) {
        return key;
    }

    protected String parser(String expressionString, StandardEvaluationContext context) {
        if (expressionString == null) {
            return null;
        }
        if (!expressionString.contains("#")) {
            return expressionString;
        }

        Expression expression = PARSER.parseExpression(expressionString);
        return expression.getValue(context, String.class);
    }

    /**
     * 根据切点解析方法信息
     *
     * @param joinPoint 切点信息
     * @return Method 原信息
     */
    protected Method getMethod(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        if (method.getDeclaringClass().isInterface()) {
            try {
                method = joinPoint.getTarget().getClass().getDeclaredMethod(joinPoint.getSignature().getName(),
                        method.getParameterTypes());
            } catch (SecurityException | NoSuchMethodException e) {
                throw new RuntimeException(e);
            }
        }
        return method;
    }

}
