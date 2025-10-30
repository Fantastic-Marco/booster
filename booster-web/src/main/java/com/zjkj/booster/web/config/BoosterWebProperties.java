package com.zjkj.booster.web.config;

import cn.hutool.core.collection.ListUtil;
import com.zjkj.booster.common.constant.HeaderConstants;
import com.zjkj.booster.web.interceptor.InnerApiInterceptor;
import com.zjkj.booster.web.interceptor.TenantInterceptor;
import com.zjkj.booster.web.interceptor.UserInterceptor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.Ordered;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import java.util.*;

/**
 * <p>
 *
 * @author qinkangdeid
 * @since 2020-08-08 23:18
 * </p>
 */
@Data
@Accessors(chain = true)
@ConfigurationProperties("booster.web")
public class BoosterWebProperties implements InitializingBean {
    @Resource
    private ObjectProvider<BoosterWebCustomizer> customizerProvider;

    /**
     * api打印日志配置
     */
    private ApiLoggingProperties apiLogging = new ApiLoggingProperties();

    /**
     * InnerApi
     */
    private InterceptorProperties innerApi = new InterceptorProperties(true,
            InnerApiInterceptor.class,
            ListUtil.toList("/**"),
            ListUtil.toList(),
            10);

    /**
     * 租户配置
     */
    private InterceptorProperties tenant = new InterceptorProperties(true,
            TenantInterceptor.class,
            ListUtil.toList("/**"),
            ListUtil.toList(),
            20);

    /**
     * 用户认证
     */
    private InterceptorProperties userAuth = new InterceptorProperties(true,
            UserInterceptor.class,
            ListUtil.toList("/**"),
            ListUtil.toList("/jobs/**"),
            30);

    /**
     * 其它拦截器
     */
    private List<InterceptorProperties> additionalInterceptors = new ArrayList<>();

    /**
     * 添加拦截器
     */
    public BoosterWebProperties additionalInterceptor(InterceptorProperties interceptorProperties) {
        additionalInterceptors.add(interceptorProperties);
        return this;
    }


    @Data
    @Accessors(chain = true)
    public static class ApiLoggingProperties {
        /**
         * 是否开启api日志
         */
        private boolean enable = true;

        /**
         * 要打印的自定义header
         */
        private List<String> headers = Arrays.asList(
                HeaderConstants.SYSTEM_CODE,
                HeaderConstants.TENANT_ID,
                HeaderConstants.USER_ID_HEAD
        );
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Accessors(chain = true)
    public static class InterceptorProperties {
        /**
         * 是否启用证拦截器, 默认true
         */
        private boolean enable = true;

        /**
         * 拦截器类
         */
        private Class<? extends HandlerInterceptor> interceptor;

        /**
         * 拦截的url
         */
        private List<String> includePatterns = new ArrayList<>();

        /**
         * 排除的url
         */
        private List<String> excludePatterns = new ArrayList<>();

        /**
         * 排序
         */
        private int order = Ordered.LOWEST_PRECEDENCE;

        /**
         * 追加排除url
         */
        public InterceptorProperties addExcludePatterns(String... patterns) {
            excludePatterns.addAll(Arrays.asList(patterns));
            return this;
        }

    }


    @Override
    public void afterPropertiesSet() {
        customizerProvider.ifAvailable(customizer -> {
            customizer.customize(this);
        });
    }

}

