package com.zjkj.booster.common.enums;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/29 下午3:29
 */
public enum Quarter implements BaseEnum<Integer>{
    /** 第一季度 */
    Q1(1),
    /** 第二季度 */
    Q2(2),
    /** 第三季度 */
    Q3(3),
    /** 第四季度 */
    Q4(4);

    // ---------------------------------------------------------------
    private final int code;

    Quarter(int code) {
        this.code = code;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    /**
     * 将 季度int转换为Season枚举对象<br>
     *
     * @see #Q1
     * @see #Q2
     * @see #Q3
     * @see #Q4
     *
     * @param intValue 季度int表示
     * @return {@link Quarter}
     */
    public static Quarter of(int intValue) {
        switch (intValue) {
            case 1:
                return Q1;
            case 2:
                return Q2;
            case 3:
                return Q3;
            case 4:
                return Q4;
            default:
                return null;
        }
    }
}

