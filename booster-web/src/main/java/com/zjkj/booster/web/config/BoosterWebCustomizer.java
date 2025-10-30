package com.zjkj.booster.web.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * 用于硬编码web配置：BoosterWebProperties
 *
 * <pre>
 * 配置用户拦截器：
 * {@code
 *  @Bean
 *  public BoosterWebCustomizer boosterWebCustomizer() {
 *      return webProperties -> {
 *          // 配置用户拦截器
 *          webProperties.getUserAuth()
 *                  .setEnable(true)
 *                  // 覆盖拦截url
 *                  .setIncludePatterns(List.of(
 *                          "/web/**"
 *                  ))
 *                  // 追加白名单url
 *                  .addExcludePatterns(
 *                          "/inner/order/**",
 *                          "/inner/order/aa/**"
 *                  );
 *      };
 *  }
 *  }
 * </pre>
 *
 * @author zhongym
 */
public interface BoosterWebCustomizer {

    /**
     * 可覆盖web配置
     *
     * @param properties web配置
     */
    void customize(BoosterWebProperties properties);

}
