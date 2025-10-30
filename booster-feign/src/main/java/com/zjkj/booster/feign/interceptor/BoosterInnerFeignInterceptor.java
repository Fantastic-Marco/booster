package com.zjkj.booster.feign.interceptor;

import com.zjkj.booster.common.constant.HeaderConstants;
import com.zjkj.booster.feign.util.InnerParser;
import feign.MethodMetadata;
import feign.RequestInterceptor;
import feign.RequestTemplate;

/**
 * @author zhongym
 */
public class BoosterInnerFeignInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate template) {
        if (template.headers().get(HeaderConstants.INNER) != null) {
            return;
        }
        // 判断Feign方法或者接口上面是否标记@Inner
        MethodMetadata metadata = template.methodMetadata();
        if (InnerParser.isInnerApi(metadata)) {
            template.header(HeaderConstants.INNER, HeaderConstants.INNER_Y);
        }
    }

}
