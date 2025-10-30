package com.zjkj.booster.messaging.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

/**
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/8/17 下午3:18
 */
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
@Accessors(chain = true)
@Data
public class MessageParam implements Serializable {
    private static final long serialVersionUID = 4295504186833219675L;
    /**
     * 参数名称
     */
    private String paramName;
    /**
     * 参数值
     */
    private Object paramValue;
}