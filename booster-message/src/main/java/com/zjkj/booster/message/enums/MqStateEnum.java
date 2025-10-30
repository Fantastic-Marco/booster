package com.zjkj.booster.message.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * 处理状态  1：待处理；2：处理成功；3：处理失败；
 *
 * @author zhongym
 */
@Getter
@RequiredArgsConstructor
public enum MqStateEnum {
    /**
     * 待处理
     */
    WAIT_HANDLE(1, "待处理"),
    /**
     * 处理成功
     */
    SUCC_HANDLE(2, "处理成功"),
    /**
     * 处理失败
     */
    FAIL_HANDLE(3, "处理失败"),

    ;
    private final Integer code;
    private final String desc;

    public static Optional<MqStateEnum> fromCode(Integer code) {
        return Stream.of(values())
                .filter(it -> it.getCode().equals(code))
                .findFirst();
    }
}
