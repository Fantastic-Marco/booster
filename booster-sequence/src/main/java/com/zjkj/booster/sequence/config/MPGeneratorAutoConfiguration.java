package com.zjkj.booster.sequence.config;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.zjkj.booster.sequence.id.CosidIdentifierGenerator;
import lombok.extern.slf4j.Slf4j;
import me.ahoo.cosid.IdGenerator;
import me.ahoo.cosid.provider.IdGeneratorProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.DependsOn;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.Optional;


/**
 * 序列自动配置
 *
 * @author qinkangdeid
 * @date 2022/08/26
 */
@Slf4j
@AutoConfiguration(beforeName = "com.baomidou.mybatisplus.autoconfigure.IdentifierGeneratorAutoConfiguration")
@ConditionalOnClass(IdentifierGenerator.class)
public class MPGeneratorAutoConfiguration {


    @Value(value = "${cosid.snowflake.mp-generator:__share__}")
    private String mpGenerator;

    /**
     * id生成器
     */
    @Resource
    private IdGeneratorProvider idGeneratorProvider;

    /**
     * 集成MP的ID生成器
     * <p>
     * 默认的是__share__生成器 可配置自定义的默认生成器
     *
     * @return {@link IdentifierGenerator}
     */
    @Bean
    @DependsOn(value = {"shareSnowflakeId"})
    public IdentifierGenerator identifierGenerator() {
        Optional<IdGenerator> idGenerator = idGeneratorProvider.get(mpGenerator);
        Assert.isTrue(idGenerator.isPresent(), "请配置正确的ID生成器名称或直接使用默认生成器");
        return new CosidIdentifierGenerator(idGenerator.get());
    }

}
