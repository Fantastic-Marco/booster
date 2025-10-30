package com.zjkj.booster.canal.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author ：chazz
 * @version :1.0
 */
@Getter
@AllArgsConstructor
public enum CanalSQLTypeEnum {
    /**
     * 表结构变更
     */
    ALTER("ALTER", "修改结构"),
    /**
     * 插入
     */
    INSERT("INSERT", "插入"),
    /**
     * 更新
     */
    UPDATE("UPDATE", "更新"),
    /**
     * 删除
     */
    DELETE("DELETE", "删除");

    private final String type;
    private final String desc;

    public String getValue() {
        return this.type;
    }
}
