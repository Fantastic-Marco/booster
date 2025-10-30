package com.zjkj.booster.oss.config;

import com.zjkj.booster.oss.util.ConvertOssPathUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * @author zhongym
 */
@AutoConfiguration
public class OssAutoConfiguration implements InitializingBean {
    @Autowired
    private OssProperties ossProperties;
    @Autowired
    private BoosterOssProperties boosterOssProperties;

    @Override
    public void afterPropertiesSet() {
        ConvertOssPathUtils.setOssProperties(ossProperties);
        ConvertOssPathUtils.setBoosterOssProperties(boosterOssProperties);
    }


    @AutoConfiguration
    public static class Embedded {

        @Bean
        @ConfigurationProperties(prefix = OssProperties.PREFIX)
        public OssProperties ossProperties() {
            return new OssProperties();
        }

        @Bean
        @ConfigurationProperties(prefix = "booster.oss.multiple")
        public BoosterOssProperties boosterOssProperties() {
            return new BoosterOssProperties();
        }
    }
}
