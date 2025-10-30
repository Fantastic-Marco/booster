package com.zjkj.booster.common.user;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 用户
 *
 * @author zhongym
 */
@Data
@Accessors(chain = true)
public class UserContent implements Serializable {
    private static final long serialVersionUID = 6566310484170309661L;
    /**
     * 当前用户id
     */
    private Long currentUserId;
    /**
     * 当前用户编号
     */
    private String currentUserCode;
    /**
     * 当前用户名称
     */
    private String currentUserName;
    /**
     * 当前用户部门id
     */
    private Long currentDepartmentId;

    /**
     * 租户ID（对应南京sso companyId）
     */
    private Long tenantId;

    /**
     * 系统编码
     */
    private String systemCode;

    /**
     * 百布用户ID
     */
    private String baiBuUserId;

    /**
     * 对应的token
     */
    private String ssoToken;
    /**
     * 对应的语言
     */
    private String language;

    /**
     * 扩展字段
     */
    private String ext;
}
