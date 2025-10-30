package com.zjkj.booster.web.interceptor;

import cn.hutool.core.util.StrUtil;
import com.zjkj.booster.common.exception.AccessDeniedException;
import com.zjkj.booster.common.constant.HeaderConstants;
import com.zjkj.booster.web.util.ApiHolder;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * {@code  @InnerApi} 拦截器，判断调用InnerApi是否携带{@code Inner=Y}请求头
 *
 * @author zhongym
 */
public class InnerApiInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // 判断是否标记@InnerApi的接口
        if (!ApiHolder.getApiHolder(handler).isInnerApi()) {
            return true;
        }
        //请求头必须携带Inner=Y
        String header = request.getHeader(HeaderConstants.INNER);
        if (!StrUtil.equals(HeaderConstants.INNER_Y, header)) {
            throw new AccessDeniedException("Access is denied");
        }
        return true;
    }
}
