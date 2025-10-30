package com.zjkj.booster.owl.config;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/26 下午4:20
 */
@Getter
@Setter
public class GuardProperties {
    public static final String PREFIX = "framework.guard";


    /**
     * 飞书
     */
    private List<FeiShu> feiShus;


    @Getter
    @Setter
    public static class FeiShu {
        /**
         * 通知类型
         */
        private String noticeType;
        /**
         * 应用程序类型
         */
        private String appType;
    }
}
