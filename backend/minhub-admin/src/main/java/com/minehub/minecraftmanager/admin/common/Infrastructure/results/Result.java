package com.minehub.minecraftmanager.admin.common.Infrastructure.results;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 全局响应统一结构封装
 *
 * @author 超超热爱生活
 * @since 1.0.0
 *
 * @param <T>   响应数据类型
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> implements Serializable {

    private int code;       // 响应码
    private String message; // 消息内容
    private T data;         // 数据载体
    private Long timestamp; // 时间戳

    /**
     * 无数据成功响应
     *
     * @return      仅包含成功状态码和默认消息的响应对象
     * @param <T>   响应数据类型
     */
    public static <T> Result<T> success() {
        Result<T> r =  new Result<>();
        r.setCode(ResultCode.SUCCESS.getCode());
        r.setMessage(ResultCode.SUCCESS.getMessage());
        r.setData(null);
        r.timestamp = System.currentTimeMillis();
        return r;
    }

    /**
     * 带数据的成功响应
     *
     * @param data  响应数据
     * @param <T>   响应数据类型
     * @return      包含成功状态码、默认消息及业务数据的响应对象
     */
    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(ResultCode.SUCCESS.getCode());
        r.setMessage(ResultCode.SUCCESS.getMessage());
        r.setData(data);
        r.setTimestamp(System.currentTimeMillis());
        return r;
    }

    /**
     * 自定义状态码的成功响应
     *
     * @param code      自定义响应码
     * @param message   自定义消息
     * @param data      响应数据
     * @param <T>       响应数据类型
     * @return          包含指定状态码、消息及数据的响应对象
     */
    public static <T> Result<T> success(ResultCode code, String message, T data) {
        Result<T> r =  new Result<>();
        r.setCode(code.getCode());
        r.setMessage(message);
        r.setData(data);
        r.setTimestamp(System.currentTimeMillis());
        return r;
    }

    /**
     * 错误响应
     *
     * @param code      错误状态码, 参见 {@link ResultCode}
     * @param message   错误描述信息
     * @param <T>       响应数据类型
     * @return          包含错误状态码和描述信息的响应对象
     */
    public static <T> Result<T> error(ResultCode code, String message) {
        Result<T> r = new Result<>();
        r.code = code.getCode();
        r.setMessage(message);
        r.setData(null);
        r.setTimestamp(System.currentTimeMillis());
        return r;
    }

}
