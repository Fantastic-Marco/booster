package com.zjkj.booster.json.config;

import lombok.Data;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/8 下午5:54
 */
@Data
public class BoosterJsonProperties {
    /**
     * 原始的
     * <pre>
     *     为了兼容旧的版本,默认为FALSE
     * </pre>
     */
    private Boolean original = Boolean.FALSE;
}
