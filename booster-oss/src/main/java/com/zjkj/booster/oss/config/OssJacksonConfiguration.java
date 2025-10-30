package com.zjkj.booster.oss.config;

import com.zjkj.booster.oss.jackson.ConvertOssPathAnnotationHandler;
import com.zjkj.booster.oss.jackson.YibuyunConvertOssPathAnnotationHandler;
import com.zjkj.booster.json.jackson.annotation.AnnotationJacksonHandlers;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 * @author zhongym
 */
@AutoConfiguration
public class OssJacksonConfiguration implements InitializingBean {

    @Override
    public void afterPropertiesSet() throws Exception {
        // 注册注解处理器
        AnnotationJacksonHandlers.register(new ConvertOssPathAnnotationHandler());
        // 兼容yibuyun-framework @ConvertOssPath
        if (YibuyunConvertOssPathAnnotationHandler.isAvailable()) {
            AnnotationJacksonHandlers.register(new YibuyunConvertOssPathAnnotationHandler());
        }
    }

}
