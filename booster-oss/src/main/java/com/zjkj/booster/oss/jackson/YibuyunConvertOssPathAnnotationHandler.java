package com.zjkj.booster.oss.jackson;

import com.zjkj.booster.common.exception.CheckedException;
import org.springframework.util.ClassUtils;

import java.lang.annotation.Annotation;

/**
 * 兼容yibuyun-framework @ConvertOssPath
 *
 * @author zhongym
 */
public class YibuyunConvertOssPathAnnotationHandler extends ConvertOssPathAnnotationHandler {
    private static final String FRAMEWORK_CONVERT_OSS_PATH = "cn.yibuyun.framework.json.ConvertOssPath";

    /**
     * 判断当前环境下是否存在yibuyun-framework @ConvertOssPath 类
     *
     * @return
     */
    public static boolean isAvailable() {
        return ClassUtils.isPresent(FRAMEWORK_CONVERT_OSS_PATH,
                YibuyunConvertOssPathAnnotationHandler.class.getClassLoader());
    }

    @Override
    @SuppressWarnings("all")
    public Class<Annotation> annotation() {
        try {
            return (Class<Annotation>) Class.forName(FRAMEWORK_CONVERT_OSS_PATH);
        } catch (Exception e) {
            throw new CheckedException(e);
        }
    }
}