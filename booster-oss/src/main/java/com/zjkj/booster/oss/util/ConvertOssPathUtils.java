package com.zjkj.booster.oss.util;

import com.zjkj.booster.oss.config.BoosterOssProperties;
import com.zjkj.booster.oss.config.OssProperties;
import com.zjkj.booster.util.Strings;
import com.zjkj.booster.util.collection.Collections;
import com.zjkj.booster.util.collection.Lists;
import com.zjkj.booster.util.reflect.VariableReference;
import com.zjkj.booster.util.spring.context.SpringContextHolder;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.stream.Collectors;

/**
 * Oss路径转换工具类
 *
 * @author suxianqi
 */
public final class ConvertOssPathUtils {
    private static final String INCLUDE = "http";

    private static OssProperties ossProperties;
    private static BoosterOssProperties boosterOssProperties;

    public static void setOssProperties(OssProperties ossProperties) {
        ConvertOssPathUtils.ossProperties = ossProperties;
    }

    public static void setBoosterOssProperties(BoosterOssProperties boosterOssProperties) {
        ConvertOssPathUtils.boosterOssProperties = boosterOssProperties;
    }


    /**
     * 获取oss文件路径（移除oss域名）
     *
     * @param ossUrl 有效的oss url
     * @return 文件路径
     */
    public static String extractPath(String ossUrl) {
        if (Strings.isBlank(ossUrl)) {
            return ossUrl;
        }
        final var properties = getProperties();
        final var bool = new VariableReference<Boolean>();
        bool.setVariable(Boolean.FALSE);
        for (OssProperties oss : properties) {
            final var path = extractPath(ossUrl, oss, bool);
            if (bool.getVariable()) {
                return path;
            }
        }
        return ossUrl;
    }

    private static String extractPath(String ossUrl, final OssProperties ossProperties, final VariableReference<Boolean> bool) {
        String ossDomain = ossProperties.getDomain();
        if (ossUrl.contains(ossDomain)) {
            bool.setVariable(Boolean.TRUE);
            return ossUrl.replace(ossDomain, "");
        }
        return ossUrl;
    }

    /**
     * 转换并兼容oss路径拼接 (拼接oss域名)
     *
     * @param text 路径名
     * @return 全路径名
     */
    public static String convertOssUrl(String text) {
        if (Strings.isBlank(text)) {
            return text;
        }
        final var properties = getProperties();
        final var bool = new VariableReference<Boolean>();
        bool.setVariable(Boolean.FALSE);
        for (OssProperties oss : properties) {
            final var path = convertOssUrl(text, oss, bool);
            if (bool.getVariable()) {
                return path;
            }
        }
        return text;
    }

    private static List<OssProperties> getProperties() {
        return getBoosterOssProperties().getNode();
    }

    private static String convertOssUrl(String text, final OssProperties ossProperties, final VariableReference<Boolean> bool) {
        String ossDomain = ossProperties.getDomain();
        // 用于处理多个同名重复处理的情况，例如 /a.jgp,/a.jpg
        Set<String> processed = new HashSet<>();
        Matcher matcher = ossProperties.getPatternObj().matcher(text);
        while (matcher.find()) {
            String path = matcher.group();
            if (!path.contains(INCLUDE) && processed.add(path)) {
                text = text.replace(path, ossDomain + path);
                bool.setVariable(Boolean.TRUE);
            }
        }
        return text;
    }

    private static OssProperties getOssProperties() {
        if (ConvertOssPathUtils.ossProperties != null) {
            return ConvertOssPathUtils.ossProperties;
        }
        // 从容器中获取
        return SpringContextHolder.getBean(OssProperties.class);
    }

    private static BoosterOssProperties getBoosterOssProperties() {
        // 从容器中获取
        final var boosterOssProperties = Objects.nonNull(ConvertOssPathUtils.boosterOssProperties) ? ConvertOssPathUtils.boosterOssProperties :
                SpringContextHolder.getBean(BoosterOssProperties.class);
        setProperties(boosterOssProperties);
        return boosterOssProperties;
    }

    private static void setProperties(final BoosterOssProperties boosterOssProperties) {
        final var nodes = boosterOssProperties.getNode();
        final var ossProperties = getOssProperties();
        if (Collections.isEmpty(nodes)) {
            boosterOssProperties.setNode(Lists.newArrayList(ossProperties));
        }
        if (!nodes.stream().map(OssProperties::getDomain).collect(Collectors.toSet()).contains(ossProperties.getDomain())) {
            nodes.add(ossProperties);
        }
    }
}
