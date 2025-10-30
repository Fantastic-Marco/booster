package com.zjkj.booster.web.interceptor;

import cn.hutool.core.util.StrUtil;
import com.zjkj.booster.common.constant.CommonConstants;
import com.zjkj.booster.common.constant.HeaderConstants;
import com.zjkj.booster.common.tenant.TenantContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author zhongym
 */
@Slf4j
public class TenantInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        String headerTenantId = request.getHeader(HeaderConstants.TENANT_ID);
        log.debug("获取header中的租户ID为:{}", headerTenantId);

        if (StrUtil.isNotBlank(headerTenantId) && !StrUtil.equals(CommonConstants.UNDEFINED_STR, headerTenantId)) {
            TenantContextHolder.setTenantId(Long.parseLong(headerTenantId));
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {
        TenantContextHolder.clear();
    }
}
