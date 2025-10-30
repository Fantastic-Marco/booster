package com.zjkj.booster.oss.config;

import lombok.Data;
import org.springframework.beans.factory.InitializingBean;

import java.util.regex.Pattern;

/**
 * @author zhongym
 */
@Data
public class OssProperties implements InitializingBean {
    private static final String OSS_PATTERN = "((http(s)?://[a-z.]{1,32}\\.[a-z]{2,})([A-Za-z0-9/]*))?/\\w{1,}(\\.([a-zA-Z0-9]){3,4}){1}";

    public static final String PREFIX = "booster.oss";

    /**
     * oss服务器域名匹配正则
     */
    private String pattern = OSS_PATTERN;

    /**
     * oss服务器域名
     */
    public String domain;

    /**
     * ossPattern的缓存，不需要配置
     */
    private Pattern patternObj = Pattern.compile(pattern);

    @Override
    public void afterPropertiesSet() {
        // 刷新缓存
        patternObj = Pattern.compile(pattern);
    }
}
