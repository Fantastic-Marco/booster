package com.zjkj.booster.canal.listener;


import com.zjkj.booster.canal.enums.CanalMqReplyMode;

import java.util.List;

/**
 * DmlCanalEventListener监听器
 * @author chazz
 */
public interface DmlCanalEventListener<T> {

    /**
     * 新增记录
     * @param data  实体列表
     * @return 消息答应模式
     */
    default CanalMqReplyMode onInsert(List<T> data){
        return CanalMqReplyMode.ACK;
    }

    /**
     * 更新记录
     * @param old    修改前字段值列表
     * @param data   修改后实体列表
     * @return 消息答应模式
     */
    default CanalMqReplyMode onUpdate(List<T> old, List<T> data){
        return CanalMqReplyMode.ACK;
    }

    /**
     * 删除记录
     * @param data  实体列表
     * @return 消息答应模式
     */
    default CanalMqReplyMode onDelete(List<T> data){
        return CanalMqReplyMode.ACK;
    }

}
