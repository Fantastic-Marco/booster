CREATE TABLE `message_record`
(
    `message_id`   bigint UNSIGNED                NOT NULL COMMENT '消息id',
    `md5`          varchar(64)                    NOT NULL DEFAULT '' COMMENT '消息md5值',
    `type`         tinyint                        NOT NULL COMMENT '类型  1：生产者，2：消费者',
    `biz_type`     varchar(100)                   NOT NULL COMMENT '业务类型: product-生产者、 ',
    `exchange`     varchar(100)                   NOT NULL DEFAULT '' COMMENT '交换机',
    `queue`        varchar(100)                   NOT NULL DEFAULT '' COMMENT '队列',
    `routing_key`  varchar(100)                   NOT NULL DEFAULT '' COMMENT '路由key',
    `mq_content`   text                           NULL COMMENT '消息内容json',
    `state`        tinyint                        NOT NULL DEFAULT '1' COMMENT '处理状态  1：待处理；2：处理成功；3：处理失败；',
    `retry`        tinyint                        NOT NULL DEFAULT '-1' COMMENT '重试次数',
    `remark`       varchar(2000)                  NOT NULL DEFAULT '' COMMENT '备注',
    `finish_time`  datetime                       NULL COMMENT '处理成功时间',
    `system_code`  varchar(100)                   NULL COMMENT '系统编码',
    `tenant_id`    bigint                         NULL COMMENT '租户id',
    `deleted`      tinyint                        NOT NULL DEFAULT '0' COMMENT '逻辑删除 0 否 1是',
    `creator_id`   bigint                         NULL COMMENT '创建人id',
    `creator_name` varchar(20)                    NULL COMMENT '创建人名称',
    `reviser_id`   bigint                         NULL COMMENT '修改人id',
    `created_time` datetime                       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `revised_time` datetime                       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
    PRIMARY KEY (`message_id`),
    KEY `idx_md5` (`md5`),
    KEY `idx_created_time` (`created_time`),
    KEY `idx_revised_time` (`revised_time`),
    KEY `idx_exchange` (`exchange`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_general_ci COMMENT ='mq消息记录';