package com.wordlearning.WordCCB.common;

// 使用字段直接访问，避免使用lombok的getter/setter
public class Result<T> {
    public Integer code; // 响应码，0表示成功，非0表示失败
    public String message; // 响应消息
    public T data; // 响应数据

    // 成功响应
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = 0;
        result.message = "success";
        result.data = data;
        return result;
    }

    // 失败响应
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.code = code;
        result.message = message;
        return result;
    }

    // 通用错误响应
    public static <T> Result<T> error(String message) {
        return error(1, message);
    }
}