package com.zjkj.booster.common.protocol;

import com.zjkj.booster.common.annotation.JsonNumberFormat;
import com.zjkj.booster.common.enums.NetworkCode;
import com.zjkj.booster.common.exception.RemoteAccessException;
import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 *     响应体
 * </pre>
 *
 * @author ：qinwenxuan
 * @version :1.0
 * @date ：Created in 2023/3/16 下午5:06
 */
@ToString
@NoArgsConstructor
public class DataResponse<T> implements Serializable {
    private static final long serialVersionUID = 5029711818447675233L;
    /**
     * 描述业务流程是否成功
     * <ol>
     *     <li>true : 成功</li>
     *     <li>false : 失败</li>
     * </ol>
     */
    @Getter
    private boolean successful;

    /**
     * 响应CODE
     * <ol>
     *     <li>200 : 成功</li>
     *     <li>500 : 服务异常</li>
     * </ol>
     */
    @Getter
    private String code;

    /**
     * 响应信息
     */
    @Getter
    @Setter
    private String message;

    /**
     * 响应数据
     */
    @Getter
    @Setter
    @JsonNumberFormat
    private T data;


    public void setCode(String code) {
        this.code = code;
        this.successful = NetworkCode.OK.getCode().equals(code);
    }

    public static <T> DataResponse<T> ok() {
        return of(NetworkCode.OK.getCode(), NetworkCode.OK.getMessage());
    }

    public static <T> DataResponse<T> ok(T data) {
        return of(data, NetworkCode.OK.getCode(), NetworkCode.OK.getMessage());
    }

    public static <T> DataResponse<T> ok(T data, String msg) {
        return of(data, NetworkCode.OK.getCode(), msg);
    }

    public static <T> DataResponse<T> failed() {
        return of(NetworkCode.SERVER_ERROR.getCode(), NetworkCode.SERVER_ERROR.getMessage());
    }

    public static <T> DataResponse<T> failed(String msg) {
        return of(NetworkCode.SERVER_ERROR.getCode(), msg);
    }

    public static <T> DataResponse<T> failed(ResponseCode responseCode) {
        return of(responseCode.getCode(), responseCode.getMessage());
    }

    public static <T> DataResponse<T> failed(ResponseCode responseCode, String msg) {
        return of(responseCode.getCode(), msg);
    }

    public static <T> DataResponse<T> failed(T data) {
        return of(data, NetworkCode.SERVER_ERROR.getCode(), NetworkCode.SERVER_ERROR.getMessage());
    }

    public static <T> DataResponse<T> failed(T data, String msg) {
        return of(data, NetworkCode.SERVER_ERROR.getCode(), msg);
    }

    public static <T> DataResponse<T> of(String code, String msg) {
        return of(null, code, msg);
    }

    public static <T> DataResponse<T> of(T data, String code, String msg) {
        DataResponse<T> response = new DataResponse<>();
        response.setCode(code);
        response.setData(data);
        response.setMessage(msg);
        return response;
    }

    public DataResponse<T> checkIsSuccess() {
        if (!isSuccessful()) {
            throw new RemoteAccessException(this.getCode(), this.getMessage());
        }
        return this;
    }

    public T checkAndGet() {
        return this.checkIsSuccess().getData();
    }
}
