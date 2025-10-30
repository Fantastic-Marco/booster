package com.zjkj.booster.data.mybatis.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 属性配置
 *
 * @author zhongym
 */
@Slf4j
@Data
@ConfigurationProperties(prefix = BoosterDataPermissionProperties.PREFIX)
public class BoosterDataPermissionProperties implements Serializable {
    public static final String PREFIX = "booster.data.permission";

    /**
     * 是否启用插件
     */
    private boolean enabled = false;

    /**
     * 是否全局启用
     * <p>
     * 默认情况下，需要在方法上添加注解@DataPermission开启
     */
    private boolean global = false;

    /**
     * 默认的字段名
     */
    private String defaultColumn = "owner_id";

    /**
     * 需求添加数据权限的的表
     */
    private List<TableProperties> tables = new ArrayList<>();

}

