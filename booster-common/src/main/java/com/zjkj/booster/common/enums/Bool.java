package com.zjkj.booster.common.enums;

import com.zjkj.booster.common.constant.CommonConstants;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * @author laihaibing
 * @since 2022/2/26 21:28
 */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum Bool implements BaseEnum<Integer> {

    /**
     * 是
     */
    YES(CommonConstants.YES),

    /**
     * 否
     */
    NO(CommonConstants.NO),

    ;
    private final Integer code;


    @Override
    public Integer getCode() {
        return code;
    }

    /**
     * 转换布尔
     *
     * @return boolean
     */
    public boolean asBoolean() {
        return Objects.equals(code, CommonConstants.YES);
    }

    public static Bool fromName(String name) {
        return Arrays.stream(Bool.values())
                .filter(it -> it.name().equals(name))
                .findFirst()
                .orElse(null);
    }

    public static Bool fromCode(Integer code) {
        return Arrays.stream(Bool.values())
                .filter(it -> it.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    public static Bool fromBoolean(boolean code) {
        return Arrays.stream(Bool.values())
                .filter(it -> it.asBoolean() == code)
                .findFirst()
                .orElse(null);
    }

    public static boolean isTrue(Integer code) {
        return Optional.ofNullable(fromCode(code))
                .map(Bool::asBoolean)
                .orElse(false);
    }

}
