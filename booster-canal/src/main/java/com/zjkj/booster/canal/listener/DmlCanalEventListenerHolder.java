package com.zjkj.booster.canal.listener;

import com.zjkj.booster.canal.annotation.CanalEventListener;
import com.zjkj.booster.common.exception.BusinessException;
import lombok.Data;

@Data
public class DmlCanalEventListenerHolder {
    /**
     * 数据库名称：database schema
     */
    String schema = "";
    /**
     * 表名称
     */
    String table = "";
    /**
     * 表名称
     */
    String listenerKey = "";
    /**
     * 监听器
     */
    private DmlCanalEventListener<?> listener;
    /**
     * 实体类型
     */
    private Class<Object> entityCls;

    public DmlCanalEventListenerHolder(CanalEventListener eventListener) {
        if (eventListener == null){
            throw new BusinessException(listener.getClass().getName() + "没有配置@CanalEventListener注解");
        }
        this.schema = eventListener.schema();
        this.table = eventListener.table();
        this.listenerKey = this.schema + ":" + this.table;
    }
}
