package com.zjkj.booster.web.interceptor;


import cn.hutool.core.util.StrUtil;
import com.zjkj.booster.common.constant.CommonConstants;
import com.zjkj.booster.common.exception.AccessDeniedException;
import com.zjkj.booster.common.exception.NoLoginException;
import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.common.user.UserContentHolder;
import com.zjkj.booster.web.util.ApiHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.invoke.SerializedLambda;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

import static com.zjkj.booster.common.constant.HeaderConstants.*;

/**
 * 用户拦截器
 *
 * @author zhongym
 */
@Slf4j
public class UserInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // 判断当前请求是否需要认证
        if (!needAuth(request, handler)) {
            return true;
        }
        // 解析用户
        UserContent userContent = parseUser(request);
        //
        holderUser(userContent);
        return true;
    }

    /**
     * 判断当前请求是否需要认证
     */
    protected boolean needAuth(HttpServletRequest request, Object handler) {
        // 获取处理器配置信息
        ApiHolder apiHolder = ApiHolder.getApiHolder(handler);
        // 判断是否需要认证
        return apiHolder.apiAuth();
    }

    protected UserContent parseUser(HttpServletRequest request) {
        Long userId = getLongValue(request, USER_ID_HEAD, null);
        Long departmentId = getLongValue(request, CURRENT_DEPARTMENT_ID_HEAD, 0L);
        Long tenantId = getLongValue(request, TENANT_ID, null);
        String username = getStringAndDecode(request, USER_NAME_HEAD);
        String userCode = request.getHeader(USER_CODE_HEAD);
        String baiBuUserId = request.getHeader(CURRENT_BB_USER_ID_KEY);
        String systemCode = request.getHeader(SYSTEM_CODE);
        String ssoToken = request.getHeader(SSO_TOKEN);
        String language = request.getHeader(LANGUAGE);

        if (userId == null || StrUtil.isBlank(username)) {
            throw new NoLoginException("用户未登录,请重新登录!\n " + "uri：" + request.getRequestURI());
        }

        if (StrUtil.isNotBlank(ssoToken)) {
            if (Objects.isNull(tenantId) || StrUtil.isBlank(systemCode)) {
                throw new AccessDeniedException("tenantId or systemCode is empty");
            }
        }
        return new UserContent()
                .setCurrentUserId(userId)
                .setCurrentUserCode(userCode)
                .setCurrentUserName(username)
                .setCurrentDepartmentId(departmentId)
                .setBaiBuUserId(baiBuUserId)
                .setTenantId(tenantId)
                .setSystemCode(systemCode)
                .setSsoToken(ssoToken)
                .setLanguage(language);
    }

    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler,
                           ModelAndView modelAndView) {
        cleanUser();
    }


    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {
        cleanUser();
    }

    protected void holderUser(UserContent userContent) {
        UserContentHolder.set(userContent);
    }

    protected void cleanUser() {
        UserContentHolder.clean();
    }

    protected Long getLongValue(HttpServletRequest request, String name, Long defaultValue) {
        return Optional.ofNullable(request.getHeader(name))
                .map(this::str2Long)
                .orElse(defaultValue);
    }

    protected String getStringAndDecode(HttpServletRequest request, String name) {
        return Optional.ofNullable(request.getHeader(name))
                .map(it -> URLDecoder.decode(it, StandardCharsets.UTF_8))
                .orElse(null);
    }

    private Long str2Long(final String str) {
        if (!StringUtils.hasText(str) || StrUtil.equals(CommonConstants.UNDEFINED_STR, str)) {
            return null;
        }
        try {
            return Long.valueOf(str);
        } catch (NumberFormatException e) {
            log.warn("对象转换异常,{}\t{}", str, e.getLocalizedMessage());
            return null;
        }
    }


}
