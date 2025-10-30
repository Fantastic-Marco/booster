package com.zjkj.booster.data.redis.config;

import com.zjkj.booster.data.redis.commands.CacheCommands;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * @author zhongym
 */
@Slf4j
@AutoConfiguration
public class RedisCommandsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CacheCommands cacheCommands(StringRedisTemplate stringRedisTemplate,
                                       RedissonClient redissonClient) {
        return new CacheCommands(stringRedisTemplate, redissonClient);
    }
}
