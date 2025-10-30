package com.zjkj.booster.web.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.OkHttp3ClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/17 上午10:58
 */
@AutoConfiguration
public class RestTemplateConfiguration {
    @Bean
    public RestTemplate restTemplate(final RestTemplateBuilder builder) {
        return builder.requestFactory(OkHttp3ClientHttpRequestFactory.class).build();
    }
}
