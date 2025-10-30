package com.zjkj.booster.sequence.code;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * SimpleCodeRule PROCESS_CODE = new SimpleCodeRule("F", "PROCESS_CODE", "yyMMdd", "%1$04d", "加工单号");
 *
 * @author zhongym
 */
@Getter
@AllArgsConstructor
public class SimpleCodeRule implements CodeRule {
    /**
     * 代码
     */
    private final String code;

    /**
     * redis  key
     */
    private final String key;

    /**
     * 日期的前缀
     */
    private final String datePrefix;

    /**
     * 增加规则
     */
    private final String incrRule;

    /**
     * desc
     */
    private final String desc;

}
