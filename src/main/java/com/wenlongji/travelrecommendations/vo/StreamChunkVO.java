package com.wenlongji.travelrecommendations.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StreamChunkVO {
    // SSE 流式返回的"内容片段"事件,AI 每生成一段就发一次
    private String type = "chunk";
    private String content;

    public static StreamChunkVO of(String content){
        return new StreamChunkVO("chunk", content);
    }
}
