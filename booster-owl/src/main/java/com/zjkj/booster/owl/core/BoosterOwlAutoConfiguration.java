package com.zjkj.booster.owl.core;

import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.alibaba.cloud.nacos.NacosServiceManager;
import com.zjkj.booster.data.redis.commands.CacheCommands;
import com.zjkj.booster.owl.datacarrier.ExceptionMessageProducer;
import com.zjkj.booster.owl.ReportServiceGrpc;
import com.zjkj.booster.owl.aspect.MqExceptionAlarmAspect;
import com.zjkj.booster.owl.aspect.ServiceExceptionAspect;
import com.zjkj.booster.owl.catcher.DatacarrierExceptionCatcher;
import com.zjkj.booster.owl.catcher.ExceptionCatcher;
import com.zjkj.booster.owl.config.GrpcProperties;
import com.zjkj.booster.owl.nacos.NacosHelper;
import com.zjkj.booster.owl.reporter.ExceptionMessageReporter;
import com.zjkj.booster.owl.reporter.GrpcExceptionMessageReporter;
import io.grpc.ManagedChannel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/5/29 下午6:29
 */
@Slf4j
@AutoConfiguration
@ConditionalOnProperty(value = "booster.owl.enabled", havingValue = "true", matchIfMissing = true)
public class BoosterOwlAutoConfiguration {
    @ConfigurationProperties(prefix = "booster.owl")
    @Bean
    public GrpcProperties owlGrpcProperties() {
        return new GrpcProperties();
    }

    @Bean
    public NacosHelper owlNacosHelper(final NacosServiceManager nacosServiceManager, final NacosDiscoveryProperties discoveryProperties) {
        return new NacosHelper(nacosServiceManager, discoveryProperties);
    }

    @Bean
    GrpcClient owlGrpcClient(final GrpcProperties properties, final NacosHelper nacosHelper) {
        return new GrpcClient(properties, nacosHelper);
    }

    @Bean
    public ManagedChannel owlManagedChannel(final GrpcClient owlGrpcClient) {
        return owlGrpcClient.channel();
    }


    @Bean
    public ReportServiceGrpc.ReportServiceBlockingStub reportServiceBlockingStub(final ManagedChannel owlManagedChannel) {
        return ReportServiceGrpc.newBlockingStub(owlManagedChannel);
    }

    @Bean
    public ExceptionMessageReporter exceptionMessageReporter(final ReportServiceGrpc.ReportServiceBlockingStub serviceBlockingStub) {
        return new GrpcExceptionMessageReporter(serviceBlockingStub);
    }

    @Bean(destroyMethod = "shutdown")
    ClientDisruptorFactory owlClientDisruptorFactory(final ExceptionMessageReporter reporter) {
        return new ClientDisruptorFactory(reporter);
    }

    @Bean
    public ExceptionMessageProducer exceptionMessageProducer(final ClientDisruptorFactory owlClientDisruptorFactory) {
        return owlClientDisruptorFactory.producer();
    }

    @Bean
    public ExceptionCatcher exceptionCatcher(final ExceptionMessageProducer messageProducer) {
        return new DatacarrierExceptionCatcher(messageProducer);
    }

    @Bean
    public ServiceExceptionAspect serviceExceptionAspect(final ExceptionCatcher exceptionCatcher) {
        log.info("ServiceExceptionAspect-init-finished");
        return new ServiceExceptionAspect(exceptionCatcher);
    }

    @Bean
    public MqExceptionAlarmAspect mqExceptionAlarmAspect(final ExceptionCatcher exceptionCatcher, final CacheCommands commands) {
        log.info("MqExceptionAlarmAspect-init-finished");
        return new MqExceptionAlarmAspect(commands, exceptionCatcher);
    }
}
