package com.zjkj.booster.feign.interceptor;

import com.zjkj.booster.common.constant.HeaderConstants;
import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.common.user.UserContentHolder;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * OpenFeign调用全局添加用户信息到header
 *
 * @author zhongym
 */
@Slf4j
public class BoosterUserFeignInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {
        // 判断其它自定义拦截器是否处理
        if (ifPresent(requestTemplate)) {
            return;
        }

        UserContent userContent = UserContentHolder.get();
        if (userContent != null) {
            ssoUserInfo(requestTemplate, userContent);
            return;
        }

        //兼容原yibuyun-framework
        UserContent frameworkUser = getYibuyunFrameworkUser();
        if (frameworkUser != null) {
            ssoUserInfo(requestTemplate, frameworkUser);
            return;
        }

        // 从请求头中获取用户信息
        HttpServletRequest request = getHttpServletRequest();
        if (request != null) {
            ssoUserInfo(requestTemplate, request);
        }
    }

    private boolean ifPresent(RequestTemplate requestTemplate) {
        return requestTemplate.headers().get(HeaderConstants.SSO_TOKEN) != null ||
                requestTemplate.headers().get(HeaderConstants.USER_ID_HEAD) != null;
    }


    private void ssoUserInfo(RequestTemplate requestTemplate, UserContent userContent) {
        String ssoToken = Optional.ofNullable(userContent.getSsoToken())
                .orElse(Optional.ofNullable(getHttpServletRequest())
                        .map(it -> it.getHeader(HeaderConstants.SSO_TOKEN))
                        .orElse(null));
        String currentUserId = userContent.getCurrentUserId().toString();
        String userCode = userContent.getCurrentUserCode();
        String username = URLEncoder.encode(userContent.getCurrentUserName(), StandardCharsets.UTF_8);
        String currentDepartmentId = longToString(userContent.getCurrentDepartmentId());
        String baiBuUserId = userContent.getBaiBuUserId();
        String tenantId = longToString(userContent.getTenantId());
        String systemCode = userContent.getSystemCode();

        requestTemplate.header(HeaderConstants.SSO_TOKEN, ssoToken);
        requestTemplate.header(HeaderConstants.USER_ID_HEAD, currentUserId);
        requestTemplate.header(HeaderConstants.USER_CODE_HEAD, userCode);
        requestTemplate.header(HeaderConstants.USER_NAME_HEAD, username);
        requestTemplate.header(HeaderConstants.CURRENT_DEPARTMENT_ID_HEAD, currentDepartmentId);
        requestTemplate.header(HeaderConstants.CURRENT_BB_USER_ID_KEY, baiBuUserId);
        requestTemplate.header(HeaderConstants.SYSTEM_CODE, systemCode);
        if (tenantId != null) {
            requestTemplate.header(HeaderConstants.TENANT_ID, tenantId);
        }
    }

    private String longToString(Long value) {
        return value == null ? null : String.valueOf(value);
    }

    /**
     * 单点登录用户信息
     *
     * @param requestTemplate 请求模板
     * @param request         请求
     */
    private void ssoUserInfo(RequestTemplate requestTemplate, HttpServletRequest request) {
        String ssoToken = request.getHeader(HeaderConstants.SSO_TOKEN);
        String currentUserId = request.getHeader(HeaderConstants.USER_ID_HEAD);
        String userCode = request.getHeader(HeaderConstants.USER_CODE_HEAD);
        String username = request.getHeader(HeaderConstants.USER_NAME_HEAD);
        String currentDepartmentId = request.getHeader(HeaderConstants.CURRENT_DEPARTMENT_ID_HEAD);
        String baiBuUserId = request.getHeader(HeaderConstants.CURRENT_BB_USER_ID_KEY);
        String tenantId = request.getHeader(HeaderConstants.TENANT_ID);
        String systemCode = request.getHeader(HeaderConstants.SYSTEM_CODE);

        requestTemplate.header(HeaderConstants.SSO_TOKEN, ssoToken);
        requestTemplate.header(HeaderConstants.USER_ID_HEAD, currentUserId);
        requestTemplate.header(HeaderConstants.USER_CODE_HEAD, userCode);
        requestTemplate.header(HeaderConstants.USER_NAME_HEAD, username);
        requestTemplate.header(HeaderConstants.CURRENT_DEPARTMENT_ID_HEAD, currentDepartmentId);
        requestTemplate.header(HeaderConstants.CURRENT_BB_USER_ID_KEY, baiBuUserId);
        requestTemplate.header(HeaderConstants.SYSTEM_CODE, systemCode);
        requestTemplate.header(HeaderConstants.TENANT_ID, tenantId);
    }


    /**
     * 获取 HttpServletRequest
     * <p>
     * 异步调用，需要设置请求上下文
     * <pre>
     *     ServletRequestAttributes att = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
     *     RequestContextHolder.setRequestAttributes(att, true);
     * </pre>
     *
     * @return HttpServletRequest
     */
    private HttpServletRequest getHttpServletRequest() {
        try {
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            if (requestAttributes != null) {
                return ((ServletRequestAttributes) requestAttributes).getRequest();
            }
        } catch (Exception ignored) {
        }
        return null;
    }


    private UserContent getYibuyunFrameworkUser() {
        if (frameworkUserGetMethod == null) {
            return null;
        }
        try {
            Object user = frameworkUserGetMethod.invoke(null);
            if (user != null) {
                UserContent target = new UserContent();
                BeanUtils.copyProperties(user, target);
                return target;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static Method frameworkUserGetMethod = null;

    static {
        try {
            // 兼容旧项目 yibuyun-framework
            Class<?> aClass = Class.forName("cn.yibuyun.framework.bean.user.UserContentHolder");
            frameworkUserGetMethod = aClass.getDeclaredMethod("get");
        } catch (ClassNotFoundException e) {
            log.info("===================> 非yibuyun-Framework环境");
        } catch (NoSuchMethodException e) {
            log.info("===================> NO Such Method: cn.yibuyun.framework.bean.user.UserContentHolder.get()");
        }
    }
}
