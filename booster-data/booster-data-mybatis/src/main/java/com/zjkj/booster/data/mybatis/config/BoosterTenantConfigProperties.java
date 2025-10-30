package com.zjkj.booster.data.mybatis.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/21 下午3:33
 */
@Data
@ConfigurationProperties(BoosterTenantConfigProperties.PREFIX)
public class BoosterTenantConfigProperties {
    public static final String PREFIX = "booster.tenant";

    /**
     * 是否启用租户功能
     */
    private boolean enabled = false;

    /**
     * 维护租户列名称
     */
    private String column = "tenant_id";

    /**
     * 多租户的数据表集合
     */
    private List<String> tables = new ArrayList<>();
}
