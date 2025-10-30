package com.zjkj.booster.data.mybatis.permission;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhongym
 */
public interface BoosterDataPermissionHandler {
    /**
     * 数据权限是否开启
     *
     * @return 数据权限是否开启
     */
    boolean isEnable();

    /**
     * 获取当前用户可查看数据的所有人
     *
     * @return 用户ids
     */
    List<Serializable> getOwnerIds();

    /**
     * 数据权限字段
     *
     * @return 字段名称
     */
    String getColumn(String tableName);

    /**
     * 表是否需要数据权限
     *
     * @param tableName 表名
     * @return 是否需要数据权限
     */
    boolean matchTable(String tableName);
}
