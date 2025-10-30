package com.zjkj.booster.owl.exception;

import cn.hutool.core.util.StrUtil;
import lombok.Getter;
import lombok.Setter;

/**
 * 无告警异常
 * 使用该异常则不会被guard拦截和飞书告警
 *
 * @author suxianqi
 * @date 2022/7/12 11:00 上午
 */
@Getter
@Setter
public class NotAlarmException extends RuntimeException {

    private static final long serialVersionUID = 5105975237126370921L;

    public NotAlarmException(String message) {
        super(message);
    }

    public NotAlarmException(String errorMsgTemplate, Object... args) {
        throw new NotAlarmException(StrUtil.format(errorMsgTemplate, args));
    }

}
