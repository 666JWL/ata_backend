package com.wenlongji.travelrecommendations.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StreamErrorVO {
    // SSE 流式返回的"错误"事件,调用失败时发给前端
    private String error;

    public static StreamErrorVO of(String error){
        return new StreamErrorVO(error);
    }
}
