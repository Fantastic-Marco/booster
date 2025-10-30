package com.zjkj.booster.lock.resolver;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;

import java.util.List;

/**
 * 在key的前面拼接服务名，例如：
 * <p>
 * order_service:xxx
 *
 * @author zhongym
 */
@RequiredArgsConstructor
public class SvcNameKeyResolver implements KeyResolver {
    private final String applicationName;
    private final KeyResolver keyResolver;

    @Override
    public String resolver(List<String> keys, JoinPoint point) {
        String key = keyResolver.resolver(keys, point);
        // 拼接服务名
        return key.startsWith(applicationName) ? key :
                applicationName + DELIMITER + key;
    }
}
