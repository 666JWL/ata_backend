package com.wenlongji.travelrecommendations.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StreamDoneVO {
    // SSE 流式返回的"结束"事件,AI 回答结束后发给前端
    private Boolean done;

    public static StreamDoneVO of(){
        return new StreamDoneVO(true);
    }
}
