package com.zjkj.booster.messaging.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;
import java.util.stream.Stream;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/11 上午10:37
 */
@Getter
@AllArgsConstructor
public enum TransactionEnum {
    /**
     * 非事务
     * <pre>
     *     异步发送
     * </pre>
     */
    NON("non"),
    /**
     * 事务提交前
     * <pre>
     *     同步发送
     * </pre>
     */
    BEFORE("before"),
    /**
     * 事务提交后
     * <pre>
     *     同步发送
     * </pre>
     */
    AFTER("after"),

    ;
    private final String code;

    public static TransactionEnum getOne(String code) {
        return Stream.of(TransactionEnum.values()).filter(t -> Objects.equals(t.getCode(), code)).findFirst().orElse(null);
    }
}
