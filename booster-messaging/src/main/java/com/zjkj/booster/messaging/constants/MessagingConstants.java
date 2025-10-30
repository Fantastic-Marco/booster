package com.zjkj.booster.messaging.constants;

import com.zjkj.booster.common.constant.UrlVersionConstant;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:44
 */
public interface MessagingConstants {

    /**
     * 创建人ID
     */
    String OPERATOR_ID = "operatorId";
    /**
     * 创建人名称
     */
    String OPERATOR_NAME = "operatorName";
    /**
     * 创建时间
     */
    String OPERATOR_TIME = "operateTime";
    /**
     * 租户ID
     */
    String OPERATOR_TENANT_ID = "operateTenantId";
    /**
     * 消息ID
     */
    String MESSAGE_ID = "messageId";

    /**
     * 配置编码
     */
    String CONFIG_CODE = "acs_code";

    /**
     * 项目名称
     */
    String APPLICATION_NAME = "mq-service";

    /**
     * 项目inner基本路径
     */
    String INNER_BASE_PATH = "/mq" + UrlVersionConstant.INNER + UrlVersionConstant.VERSION_V1;
    /**
     * 消费执行URL
     */
    String INVOKE_PATH = UrlVersionConstant.INNER + UrlVersionConstant.VERSION_V1 +"/consumer/handle" ;
}
