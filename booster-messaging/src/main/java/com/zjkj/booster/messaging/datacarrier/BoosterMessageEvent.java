package com.zjkj.booster.messaging.datacarrier;

import com.zjkj.booster.common.user.UserContent;
import com.zjkj.booster.messaging.dto.MessageParam;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午5:36
 */
@AllArgsConstructor
@Getter
public class BoosterMessageEvent {
    /**
     * 消息报文
     */
    private final String body;

    /**
     * 配置编码
     */
    private final String code;

    /**
     * 用户信息
     */
    private final UserContent user;
    /**
     * 额外的参数
     */
    private final List<MessageParam> params;
}
