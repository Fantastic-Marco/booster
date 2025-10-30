package com.zjkj.booster.common.function;



import java.io.Serializable;
import java.util.function.BiConsumer;

/**
 * setter方法接口定义
 */
@FunctionalInterface
public interface ISetter<T, R> extends BiConsumer<T, R> , Serializable {
}
