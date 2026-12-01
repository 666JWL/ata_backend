package com.wenlongji.travelrecommendations.vo;

import lombok.Data;

import java.util.List;

@Data
public class TravelRecommendVO {
    // 旅游推荐接口的返回结构,对应 LLM 返回的 JSON
    private String city;        // 城市
    private Integer days;       // 天数
    private Double money;       // 预算
    private List<DailyItinerary> dailyItinerary;  // 每天的行程安排
    private BudgetBreakdown budgetBreakdown;      // 预算分配
    private List<String> tips;      // 提示
    private List<String> warnings;  // 注意事项

    @Data
    public static class DailyItinerary {
        // 单天的行程:上午/下午/晚上各一个时间段
        private String day;
        private String date;
        private Timeslot morning;
        private Timeslot afternoon;
        private Timeslot evening;
    }

    @Data
    public static class Timeslot {
        // 一个时间段(上午/下午/晚上)的具体安排
        private String spot;            // 景点
        private String during;          // 游览时长
        private String ticket;          // 门票价格
        private String transportation;  // 交通方式
        private String description;     // 景点介绍
    }

    @Data
    public static class BudgetBreakdown{
        // 预算分配明细
        private Double accommodation;   // 住宿
        private Double food;            // 吃饭
        private Double transportation;  // 交通
        private Double tickets;         // 门票
        private Double other;           // 其他
    }
}
