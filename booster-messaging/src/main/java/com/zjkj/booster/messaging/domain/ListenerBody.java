package com.zjkj.booster.messaging.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:14
 */
@AllArgsConstructor
@Getter
public class ListenerBody {
    /**
     * 消息报文
     */
    private final String body;

    /**
     * 配置编码
     */
    private final String code ;
}
