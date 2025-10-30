package com.zjkj.booster.messaging.config;

import lombok.Data;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/21 上午11:43
 */
@Data
public class BoosterMessagingProperties {

    /**
     * 是否开启rabbit告警处理
     */
    private Boolean enabled;
}
