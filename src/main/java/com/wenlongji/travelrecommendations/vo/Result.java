package com.wenlongji.travelrecommendations.vo;

import lombok.Data;

// 加入@Data 可以不写 get 和 set
@Data
public class Result<T> {
    // 所有接口的通用返回包装结构
    private Integer code;       // 状态码
    private String status;      // 状态(success/fail)
    private String message;     // 提示信息
    private T data;             // 真正的业务数据
    private String error;       // 错误信息
    private String rawResponse; // LLM 原始返回(出错排查用)

    // 成功
    public static <T> Result<T> ok(T data) {
        Result<T> res = new Result<>();
        res.setCode(200);
        res.setStatus("success");
        res.setMessage("操作成功");
        res.setData(data);
        return res;
    }

    // 业务异常
    public static <T> Result<T> fail() {
        Result<T> res = new Result<>();
        res.setCode(200);
        res.setStatus("fail");
        res.setMessage("操作失败");
        return res;
    }
    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> res = new Result<>();
        res.setCode(code);
        res.setStatus("fail");
        res.setMessage(message);
        return res;
    }

    // 错误
    public static <T> Result<T> err(String error, String rawResponse) {
        Result<T> res = new Result<>();
        res.setError(error);
        res.setMessage(rawResponse);
        return res;
    }

// ============= Getter & Setter =============
//    public Integer getCode() {
//        return code;
//    }
//
//    public void setCode(Integer code) {
//        this.code = code;
//    }
//
//    public String getStatus() {
//        return status;
//    }
//
//    public void setStatus(String status) {
//        this.status = status;
//    }
//
//    public String getMessage() {
//        return message;
//    }
//
//    public void setMessage(String message) {
//        this.message = message;
//    }
//
//    public T getData() {
//        return data;
//    }
//
//    public void setData(T data) {
//        this.data = data;
//    }
}
