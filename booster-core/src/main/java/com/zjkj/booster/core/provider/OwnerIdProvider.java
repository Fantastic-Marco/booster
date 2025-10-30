package com.zjkj.booster.core.provider;

import java.io.Serializable;
import java.util.List;
import java.util.function.Supplier;

/**
 * 获取当前操作用户可查看的数据所有者用户id集合
 * <p>
 * 支持Long、Integer、String类型
 *
 * @author zhongymym
 */
public interface OwnerIdProvider extends Supplier<List<Serializable>> {

}
