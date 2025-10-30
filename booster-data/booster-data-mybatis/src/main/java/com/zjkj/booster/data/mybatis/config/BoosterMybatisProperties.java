package com.zjkj.booster.data.mybatis.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author zhongym
 */
@Data
@ConfigurationProperties(prefix = "booster")
public class BoosterMybatisProperties {
    /**
     * 是否打印sql
     *
     * @see <a href="https://gitlab-scm.jzcang.cn/scf-backend/booster/-/issues/9">allow-print-mybatis-sql 在application.yml里使用没有元数据提示</a>
     */
    private boolean allowPrintMybatisSql = true;
}
