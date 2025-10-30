package com.zjkj.booster.feign.interceptor;

import com.zjkj.booster.common.constant.HeaderConstants;
import com.zjkj.booster.common.tenant.TenantContextHolder;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import lombok.extern.slf4j.Slf4j;

/**
 * feign-client 传递租户id
 *
 * @author ：qinwenxuan
 */
@Slf4j
public class BoosterTenantFeignInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate requestTemplate) {
        if (TenantContextHolder.getTenantId() == null) {
            log.debug("租户ID为空，feign拦截器 >> 跳过");
            return;
        }
        if (requestTemplate.headers().get(HeaderConstants.TENANT_ID) != null) {
            requestTemplate.header(HeaderConstants.TENANT_ID, TenantContextHolder.getTenantId().toString());
        }
    }
}
