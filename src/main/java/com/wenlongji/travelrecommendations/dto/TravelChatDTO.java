package com.wenlongji.travelrecommendations.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TravelChatDTO {
    // 旅游问答接口的入参
    @NotBlank(message = "用户输入不能为空")
    private String message;  // 用户的问题
}
