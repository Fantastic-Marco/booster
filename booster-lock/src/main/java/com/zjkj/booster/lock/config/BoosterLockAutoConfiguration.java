package com.zjkj.booster.lock.config;

import com.zjkj.booster.lock.helper.LockComponent;
import com.zjkj.booster.data.redis.commands.CacheCommands;
import com.zjkj.booster.lock.aspect.DistributedLockAspect;
import com.zjkj.booster.lock.aspect.NoRepeatSubmitAspect;
import com.zjkj.booster.lock.resolver.ExpressionKeyResolver;
import com.zjkj.booster.lock.resolver.KeyResolver;
import com.zjkj.booster.lock.resolver.SvcNameKeyResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * @author zhongym
 */
@AutoConfiguration
public class BoosterLockAutoConfiguration {

    @Bean
    public LockComponent lockComponent(CacheCommands cacheCommands) {
        return new LockComponent(cacheCommands);
    }

    @Bean
    @ConditionalOnMissingBean
    public KeyResolver keyResolver(@Value("${spring.application.name}") String applicationName) {
        return new SvcNameKeyResolver(applicationName, new ExpressionKeyResolver());
    }

    @Bean
    public DistributedLockAspect distributedLockAspect(
            CacheCommands cacheCommands,
            KeyResolver keyResolver) {
        return new DistributedLockAspect(cacheCommands, keyResolver);
    }

    @Bean
    public NoRepeatSubmitAspect noRepeatSubmitAspect(
            CacheCommands cacheCommands,
            KeyResolver keyResolver) {
        return new NoRepeatSubmitAspect(cacheCommands, keyResolver);
    }

}
