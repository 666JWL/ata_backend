package com.wenlongji.travelrecommendations.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TravelRecommendDTO {
    // 旅游推荐接口的入参
    @NotNull(message = "城市不能为空")
    private String city;   // 目的地城市
    @NotNull(message = "天数不能为空")
    @Min(value = 1, message = "天数不能小于 1 天")
    @Max(value = 30, message = "天数不能大于 30 天")
    private Integer days;  // 旅行天数
    @NotNull(message = "预算不能为空")
    @Min(value = 100, message = "预算不能小于 100 元")
    private Double money;  // 预算金额
}
