package com.zjkj.booster.sequence.config;

import com.zjkj.booster.sequence.code.BusinessCodeGenerator;
import com.zjkj.booster.sequence.code.BusinessCodeProperties;
import com.zjkj.booster.sequence.id.IdHelper;
import com.zjkj.booster.data.redis.commands.CacheCommands;
import lombok.extern.slf4j.Slf4j;
import me.ahoo.cosid.IdGenerator;
import me.ahoo.cosid.provider.IdGeneratorProvider;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.util.Assert;

import javax.annotation.Resource;


/**
 * 序列自动配置
 *
 * @author qinkangdeid
 * @date 2022/08/26
 */
@Slf4j
@DependsOn(value = {"shareSnowflakeId"})
@AutoConfiguration
public class SequenceAutoConfiguration implements InitializingBean {
    /**
     * id生成器
     */
    @Resource
    private IdGeneratorProvider idGeneratorProvider;

    @Override
    public void afterPropertiesSet() {
        IdGenerator idGenerator = idGeneratorProvider.getShare();
        Assert.isTrue(idGenerator != null, "请配置正确的SnowflakeID生成器。cosid.snowflake.enable=true");

        log.info("IdHelper init ...");
        IdHelper.setSnowflakeId(idGenerator);
    }

    @Bean
    @ConditionalOnMissingBean
    public BusinessCodeGenerator businessCodeGenerator(CacheCommands cacheCommands,final BusinessCodeProperties businessCodeProperties) {
        return new BusinessCodeGenerator(cacheCommands,businessCodeProperties);
    }
    @ConfigurationProperties(prefix = BusinessCodeProperties.PREFIX)
    @Bean
    public BusinessCodeProperties businessCodeProperties () {
        return new BusinessCodeProperties () ;
    }
}
