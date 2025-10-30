package com.zjkj.booster.canal.message;

import com.zjkj.booster.canal.enums.CanalSQLTypeEnum;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * Canal MQ消息数据对象
 *
 * @author ：chazz
 * @version :1.0
 */
@Data
@Accessors(chain = true)
@Slf4j
public class CanalMqMessage {
    private static final long serialVersionUID = -1L;
    /**
     * id
     */
    private Long id;
    /**
     * es
     */
    private Long es;
    /**
     * ts
     */
    private Long ts;
    /**
     * isDdl
     */
    private Boolean isDdl;
    /**
     * 数据库名称
     */
    private String database;
    /**
     * 表名
     */
    private String table;
    /**
     * sql
     */
    private String sql;

    /**
     * 更新之前数据
     */
    private List<Map<String, Object>> old;
    /**
     * 数据库操作数据
     */
    private List<Map<String, Object>> data;
    /**
     * 操作类型
     */
    private String type;
    /**
     * 主键列名
     */
    private List<String> pkNames;

    /**
     * mysqlType 表结构
     */
    private Map<String, String> mysqlType;

    /**
     * 是否为日志消息
     */
    private Boolean isLogMsg;


    public CanalSQLTypeEnum canalSQLType() {
        CanalSQLTypeEnum canalSQLTypeEnum = null;
        try {
            canalSQLTypeEnum = CanalSQLTypeEnum.valueOf(type.toUpperCase());
        } catch (Exception e) {
            log.warn("未知的类型\t{},转换异常\t{}", this.type, e.getLocalizedMessage());
        }
        return canalSQLTypeEnum;
    }

}
