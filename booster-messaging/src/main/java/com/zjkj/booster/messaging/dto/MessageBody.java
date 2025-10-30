package com.zjkj.booster.messaging.dto;

import com.zjkj.booster.common.user.UserContent;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午4:07
 */
@Data
public class MessageBody implements Serializable {
    private static final long serialVersionUID = -5230264116595401321L;
    /**
     * 消息报文
     */
    @NotEmpty(message = "消息报文不能为空")
    private String body;

    /**
     * 配置编码
     */
    @NotEmpty(message = "配置编码不能为空")
    private String code;

    /**
     * 额外的参数
     */
    private List<MessageParam> params;

    /**
     * 用户
     */
    private UserContent user ;
}
