package com.zjkj.booster.data.mybatis.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zhongym
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableProperties {
    /**
     * 表名
     */
    private String tableName;
    /**
     * 字段名称（可为空，使用默认的字段名）
     */
    private String columnName;
}
