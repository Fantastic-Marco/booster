package cn.yibuyun.framework.net;

import com.zjkj.booster.common.protocol.PageRespVo;
import com.zjkj.booster.common.protocol.ResponseCode;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Collection;
import java.util.Objects;

/**
 * 通讯载体, 请使用类方法创建实体
 *
 * @author itfinally
 */
@Data
@NoArgsConstructor
@Accessors(chain = true)
@Deprecated
public class DataResponse<T> implements Serializable {

    private static final long serialVersionUID = -3728403739498314674L;
    /**
     * 描述业务流程是否成功
     */
    private boolean successful;

    /**
     * 响应业务码
     */
    private String code;

    /**
     * 响应信息
     */
    private String message;

    /**
     * 响应数据
     */
    private T data;

    private DataResponse(ResponseCode responseCode, T data) {
        Objects.requireNonNull(responseCode, "响应码不能为空");

        this.code = responseCode.getCode();

        this.message = responseCode.getMessage();

        this.data = data;

        this.successful = responseCode.equals(NetworkCode.OK);
    }

    public DataResponse<T> setCode(String code) {
        this.code = code;

        this.successful = code.equals(NetworkCode.OK.getCode());

        return this;
    }

    public static <T> DataResponse<T> ok() {
        return new DataResponse<>(NetworkCode.OK, null);
    }

    public static <T> DataResponse<T> ok(T data) {
        return new DataResponse<T>(NetworkCode.OK, data);
    }

    public static <T> DataResponse<PageRespVo<T>> okAsList(Collection<T> data) {
        return DataResponse.ok(new PageRespVo<>(1, data.size(), data));
    }

    public static <T> DataResponse<T> failed() {
        return new DataResponse<T>(NetworkCode.SERVER_ERROR, null);
    }

    public static <T> DataResponse<T> failed(String message) {
        return new DataResponse<T>(NetworkCode.SERVER_ERROR, null).setMessage(message);
    }

    public static <T> DataResponse<T> failed(ResponseCode responseCode) {
        return failed(responseCode, responseCode.getMessage());
    }

    public static <T> DataResponse<T> failed(ResponseCode responseCode, String message) {
        return new DataResponse<T>(responseCode, null).setMessage(message);
    }

    public static <T> DataResponse<T> failed(DataResponse<?> response) {
        return DataResponse.<T>failed(response.getMessage()).setCode(response.getCode());
    }
}
