package com.zjkj.booster.message.store.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.zjkj.booster.data.mybatis.base.BasicWithReviserEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * mq消息日志记录
 * <p>
 *
 * 表sql脚本查看: booster-message.jar/META-INF/sql/message_record.sql
 *
 * @author zhongym
 */
@Data
@SuperBuilder
@Accessors(chain = true)
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName(value = "message_record")
public class MessageRecord extends BasicWithReviserEntity {
    private static final long serialVersionUID = 1L;
    /**
     * 消息id
     */
    @TableId(value = "message_id", type = IdType.INPUT)
    private Long messageId;
    /**
     * 消息md5值
     */
    @TableField(value = "md5")
    private String md5;
    /**
     * 类型  1：生产者，2：消息者
     */
    @TableField(value = "type")
    private Integer type;
    /**
     * 消费者类型
     */
    @TableField(value = "biz_type")
    private String bizType;
    /**
     * 交换机
     */
    @TableField(value = "exchange")
    private String exchange;
    /**
     * 队列
     */
    @TableField(value = "queue")
    private String queue;
    /**
     * 路由key
     */
    @TableField(value = "routing_key")
    private String routingKey;
    /**
     * 消息内容json
     */
    @TableField(value = "mq_content")
    private String mqContent;
    /**
     * 处理状态  1：待处理；2：处理成功；3：处理失败；
     */
    @TableField(value = "state")
    private Integer state;
    /**
     * 重试次数
     */
    @TableField(value = "retry")
    private Integer retry;
    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;
    /**
     * 处理成功时间
     */
    @TableField(value = "finish_time")
    private LocalDateTime finishTime;
    /**
     * 创建人名称
     */
    @TableField(value = "creator_name", fill = FieldFill.INSERT)
    private String creatorName;
    /**
     * 系统编码
     */
    @TableField(value = "system_code")
    private String systemCode;
    /**
     * 租户id
     */
    @TableField(value = "tenant_id")
    private Long tenantId;
}