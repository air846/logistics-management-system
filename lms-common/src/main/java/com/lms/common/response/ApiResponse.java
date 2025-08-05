package com.lms.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.lms.common.constant.CommonConstants;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一API响应格式
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 响应码
     */
    private Integer code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应数据
     */
    private T data;
    
    /**
     * 追踪ID
     */
    private String traceId;
    
    /**
     * 时间戳
     */
    private Long timestamp;
    
    public ApiResponse() {
        this.timestamp = System.currentTimeMillis();
    }
    
    public ApiResponse(Integer code, String message) {
        this();
        this.code = code;
        this.message = message;
    }
    
    public ApiResponse(Integer code, String message, T data) {
        this(code, message);
        this.data = data;
    }
    
    /**
     * 成功响应
     */
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(CommonConstants.SUCCESS_CODE, "操作成功");
    }
    
    /**
     * 成功响应带消息
     */
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(CommonConstants.SUCCESS_CODE, message);
    }

    /**
     * 成功响应带数据
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(CommonConstants.SUCCESS_CODE, "操作成功", data);
    }

    /**
     * 成功响应带消息和数据
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(CommonConstants.SUCCESS_CODE, message, data);
    }
    
    /**
     * 失败响应
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(CommonConstants.ERROR_CODE, message);
    }
    
    /**
     * 失败响应带错误码
     */
    public static <T> ApiResponse<T> error(Integer code, String message) {
        return new ApiResponse<>(code, message);
    }
    
    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return Integer.valueOf(CommonConstants.SUCCESS_CODE).equals(this.code);
    }
}
