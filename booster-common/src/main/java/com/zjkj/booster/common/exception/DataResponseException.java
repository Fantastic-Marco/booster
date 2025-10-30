package com.zjkj.booster.common.exception;

import com.zjkj.booster.common.protocol.DataResponse;

/**
 * @author zhongym
 */

public class DataResponseException extends BusinessException{
    private final DataResponse<?> dataResponse;

    public DataResponseException(DataResponse<?> dataResponse) {
        super(dataResponse.getMessage());
        this.dataResponse = dataResponse;
    }

    public DataResponse<?> getDataResponse() {
        return dataResponse;
    }
}
