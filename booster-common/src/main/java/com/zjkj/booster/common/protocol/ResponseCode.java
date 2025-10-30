package com.zjkj.booster.common.protocol;

import com.zjkj.booster.common.enums.NetworkCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 响应码接口, 主要用于为各业务定义各自的错误响应码
 *
 * @author itfinally
 */
public interface ResponseCode {

    /**
     * 通讯或业务相关的响应码
     *
     * @return 返回响应码
     */
    String getCode();

    /**
     * 通讯或业务相关的响应消息
     *
     * @return 返回响应消息
     */
    String getMessage();


    @Data
    @RequiredArgsConstructor
    class Default implements ResponseCode {
        private final String code;
        private final String message;
    }

    @Getter
    @AllArgsConstructor
    class UnprocessableErrorCode implements ResponseCode {

        private final String message;

        @Override
        public String getCode() {
            return NetworkCode.SERVER_ERROR.getCode();
        }
    }
}
