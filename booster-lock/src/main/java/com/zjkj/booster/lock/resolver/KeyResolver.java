package com.zjkj.booster.lock.resolver;

import org.aspectj.lang.JoinPoint;

import java.util.List;

/**
 * @author booster
 * @date 2020/9/25
 * <p>
 * 唯一标志处理器
 */
public interface KeyResolver {
    /**
     * redis key 拼接符号:
     */
    String DELIMITER = ":";

    /**
     * 解析处理 key
     *
     * @param keys  spl
     * @param point 接口切点信息
     * @return 处理结果
     */
    String resolver(List<String> keys, JoinPoint point);

}
