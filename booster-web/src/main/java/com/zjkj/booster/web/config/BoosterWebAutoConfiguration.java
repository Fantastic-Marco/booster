package com.zjkj.booster.web.config;

import com.zjkj.booster.common.constant.DatePatternConstants;
import com.zjkj.booster.web.config.BoosterWebProperties.InterceptorProperties;
import com.zjkj.booster.web.interceptor.InnerApiInterceptor;
import com.zjkj.booster.web.interceptor.TenantInterceptor;
import com.zjkj.booster.web.log.ApiParameterLogger;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.format.FormatterRegistry;
import org.springframework.format.datetime.standard.DateTimeFormatterRegistrar;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.time.format.DateTimeFormatter;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/17 上午10:31
 * @reference :JacksonConfiguration
 */
@AutoConfiguration
@EnableConfigurationProperties(BoosterWebProperties.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class BoosterWebAutoConfiguration implements WebMvcConfigurer {
    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private BoosterWebProperties boosterWebProperties;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // @InnerApi拦截器
        this.addInterceptor(registry, boosterWebProperties.getInnerApi());

        // 租户id拦截器
        this.addInterceptor(registry, boosterWebProperties.getTenant());

        // 用户拦截器
        this.addInterceptor(registry, boosterWebProperties.getUserAuth());

        // 其它拦截器
        boosterWebProperties.getAdditionalInterceptors().forEach(it -> {
            this.addInterceptor(registry, it);
        });
    }

    private void addInterceptor(InterceptorRegistry registry, InterceptorProperties interceptorProperties) {
        if (interceptorProperties.isEnable() && interceptorProperties.getInterceptor() != null) {
            registry.addInterceptor(createInterceptor(interceptorProperties.getInterceptor()))
                    .order(interceptorProperties.getOrder())
                    .addPathPatterns(interceptorProperties.getIncludePatterns())
                    .excludePathPatterns(interceptorProperties.getExcludePatterns());
        }
    }


    private HandlerInterceptor createInterceptor(Class<? extends HandlerInterceptor> interceptor) {
        return applicationContext.getAutowireCapableBeanFactory()
                .createBean(interceptor);
    }

    /**
     * 增加GET请求参数中时间类型转换
     * <ul>
     * <li>HH:mm:ss -> LocalTime</li>
     * <li>yyyy-MM-dd -> LocalDate</li>
     * <li>yyyy-MM-dd HH:mm:ss -> LocalDateTime</li>
     * </ul>
     *
     * @param registry
     */
    @Override
    public void addFormatters(FormatterRegistry registry) {
        DateTimeFormatterRegistrar registrar = new DateTimeFormatterRegistrar();
        registrar.setTimeFormatter(DateTimeFormatter.ofPattern(DatePatternConstants.NORM_TIME_PATTERN));
        registrar.setDateFormatter(DateTimeFormatter.ofPattern(DatePatternConstants.NORM_DATE_PATTERN));
        registrar.setDateTimeFormatter(DateTimeFormatter.ofPattern(DatePatternConstants.NORM_DATETIME_PATTERN));
        registrar.registerFormatters(registry);
    }


    /**
     * 日志打印
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "booster.web", name = "api-logging.enable", havingValue = "true", matchIfMissing = true)
    public ApiParameterLogger apiParameterLogger(BoosterWebProperties webProperties) {
        return new ApiParameterLogger(webProperties);
    }

    @Bean
    public MessageSource boosterMessageSource() {
        final var messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:i18n/messages");
        return messageSource;
    }

}
