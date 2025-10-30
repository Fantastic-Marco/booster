package com.zjkj.booster.data.mybatis.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.zjkj.booster.data.mybatis.handler.BoosterTenantHandler;
import com.zjkj.booster.data.mybatis.handler.BoosterMetaObjectHandler;
import com.zjkj.booster.data.mybatis.logging.PrintSqlInterceptor;
import org.apache.ibatis.mapping.DatabaseIdProvider;
import org.apache.ibatis.mapping.VendorDatabaseIdProvider;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;

import javax.sql.DataSource;
import java.util.List;
import java.util.Properties;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/21 下午3:51
 */

@MapperScan(basePackages = "com.zjkj.**.mapper")
@AutoConfiguration
@EnableConfigurationProperties({BoosterTenantConfigProperties.class, BoosterMybatisProperties.class})
@AutoConfigureAfter(DataSourceAutoConfiguration.class)
public class BoosterMybatisPlusAutoConfiguration {

    /**
     * sql打印插件
     */
    @Bean
    @Order(value = 1000)
    @ConditionalOnMissingBean
    public PrintSqlInterceptor printSqlInterceptor(BoosterMybatisProperties boosterMybatisProperties) {
        return new PrintSqlInterceptor(boosterMybatisProperties);
    }


    /**
     * mybatis plus 拦截器配置
     */
    @Bean
    @Order(value = 2000)
    @ConditionalOnMissingBean
    public MybatisPlusInterceptor mybatisPlusInterceptor(List<InnerInterceptor> innerInterceptors) {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        innerInterceptors.forEach(interceptor::addInnerInterceptor);
        return interceptor;
    }


    /**
     * 创建租户维护处理器对象
     *
     * @return 处理后的租户维护处理器
     */
    @Bean
    @Order(value = 10000)
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = BoosterTenantConfigProperties.PREFIX, name = "enabled", havingValue = "true", matchIfMissing = false)
    public TenantLineInnerInterceptor tenantLineInnerInterceptor(TenantLineHandler tenantLineHandler) {
        TenantLineInnerInterceptor tenantLineInnerInterceptor = new TenantLineInnerInterceptor();
        tenantLineInnerInterceptor.setTenantLineHandler(tenantLineHandler);
        return tenantLineInnerInterceptor;
    }

    /**
     * 乐观锁插件
     */
    @Bean
    @Order(value = 20000)
    @ConditionalOnMissingBean
    public OptimisticLockerInnerInterceptor optimisticLockerInnerInterceptor() {
        return new OptimisticLockerInnerInterceptor();
    }

    /**
     * 分页插件
     */
    @Bean
    @Order(value = 50000)
    @ConditionalOnMissingBean
    public PaginationInnerInterceptor paginationInnerInterceptor() {
        PaginationInnerInterceptor paginationInnerInterceptor = new PaginationInnerInterceptor();
        paginationInnerInterceptor.setMaxLimit(1000L);
        return paginationInnerInterceptor;
    }

    @Bean
    @ConditionalOnMissingBean(TenantLineHandler.class)
    public TenantLineHandler tenantLineHandler(BoosterTenantConfigProperties tenantConfigProperties) {
        return new BoosterTenantHandler(tenantConfigProperties);
    }

    /**
     * 审计字段自动填充
     *
     * @return {@link MetaObjectHandler}
     */
    @Bean
    @ConditionalOnMissingBean(MetaObjectHandler.class)
    public BoosterMetaObjectHandler mybatisPlusMetaObjectHandler() {
        return new BoosterMetaObjectHandler();
    }

    /**
     * 数据库方言配置
     *
     * @return
     */
    @Bean
    public DatabaseIdProvider databaseIdProvider() {
        VendorDatabaseIdProvider databaseIdProvider = new VendorDatabaseIdProvider();
        Properties properties = new Properties();
        properties.setProperty("SQL Server", "mssql");
        databaseIdProvider.setProperties(properties);
        return databaseIdProvider;
    }

}