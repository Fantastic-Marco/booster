package com.zjkj.booster.owl.config;

import cn.hutool.core.util.StrUtil;
import lombok.Data;

import java.util.Objects;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/26 下午4:22
 */
@Data
public class GrpcProperties {
    private final static String DEFAULT_ADDRESS = "nacos://owl-service";
    /**
     * 端口
     */
    private Integer port;
    /**
     * host
     */
    private String host;
    /**
     * ex : nacos://owl-service
     */
    private String address;

    /**
     * 是否开启OWL告警处理
     */
    private Boolean enabled;


    public boolean nacosAuthority() {
        return StrUtil.isNotBlank(this.url()) && this.url().contains("nacos");
    }

    public String url() {
        if (StrUtil.isNotBlank(this.address)) {
            return this.address;
        }
        if (StrUtil.isBlank(this.host)) {
            return DEFAULT_ADDRESS;
        }
        if (Objects.isNull(this.port)) {
            return this.host;
        }
        if (this.host.endsWith(":")) {
            return this.host.concat(String.valueOf(port));
        }
        return this.host.concat(":").concat(String.valueOf(port));
    }
}
