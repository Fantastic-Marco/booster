package com.zjkj.booster.message.config;

import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.util.spring.bean.Beans;
import lombok.Data;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author zhongym
 */
@Setter
@ConfigurationProperties(prefix = "booster.mq.config")
public class BoosterMqProperties {

    private UserContent defaultUser = new UserContent()
            .setCurrentUserId(0L)
            .setCurrentUserName("系统")
            .setCurrentDepartmentId(0L)
            .setTenantId(1L)
            .setSystemCode("CCS");

    public UserContent getUser() {
        return Beans.copyValue(defaultUser, new UserContent());
    }
}
