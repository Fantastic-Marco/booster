package com.zjkj.booster.sequence.code;

import lombok.Data;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/7/25 下午5:49
 */
@Data
public class BusinessCodeProperties {
    public static final String PREFIX = "booster.sequence.code";
    /**
     * 命名空间
     * <pre>
     *     默认:spring.application.name
     * </pre>
     */
    private String namespaces;

    /**
     * 主要用于区分环境
     * <pre>
     *     默认为空
     * </pre>
     */
    private String prefix;
}
