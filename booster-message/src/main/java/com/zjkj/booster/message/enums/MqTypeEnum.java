package com.zjkj.booster.message.enums;

import com.zjkj.booster.common.exception.BusinessException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.stream.Stream;

/**
 * 类型  1：生产者，2：消费者
 *
 * @author zhongym
 */
@Getter
@RequiredArgsConstructor
public enum MqTypeEnum {
    /**
     * 生产者
     */
    PRODUCER(1, "生产者"),

    /**
     * 消费者
     */
    CONSUMER(2, "消费者")

    ;
    private final Integer code;
    private final String desc;

    public static MqTypeEnum fromCode(Integer code) {
        return Stream.of(values())
                .filter(it -> it.getCode().equals(code))
                .findFirst()
                .orElseThrow(() -> new BusinessException("未知的类型：" + code));
    }
}
