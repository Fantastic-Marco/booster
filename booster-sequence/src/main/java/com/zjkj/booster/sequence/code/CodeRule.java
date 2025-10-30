package com.zjkj.booster.sequence.code;

/**
 * @author zhongym
 */
public interface CodeRule {
    /**
     * 代码
     */
    String getCode();

    /**
     * redis  key
     */
    String getKey();

    /**
     * 日期的前缀
     */
    String getDatePrefix();

    /**
     * 增加规则
     */
    String getIncrRule();

    /**
     * desc
     */
    String getDesc();


}
