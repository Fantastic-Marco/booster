package com.zjkj.booster.util.reflect;

import lombok.Data;

/**
 * <pre>
 *     仅仅只是为了提升变量的作用域
 * </pre>
 *
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/10 下午2:26
 */
@Data
public class VariableReference<T> {
    /**
     * 变量
     */
    private T variable;
}
