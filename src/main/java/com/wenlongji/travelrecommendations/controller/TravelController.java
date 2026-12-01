package com.wenlongji.travelrecommendations.controller;

import com.wenlongji.travelrecommendations.dto.TravelChatDTO;
import com.wenlongji.travelrecommendations.dto.TravelRecommendDTO;
import com.wenlongji.travelrecommendations.service.TravelService;
import com.wenlongji.travelrecommendations.vo.Result;
import com.wenlongji.travelrecommendations.vo.TravelRecommendVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/travel")
@RequiredArgsConstructor
public class TravelController {
    // 旅游相关的 HTTP 接口入口,接收前端请求并调用 TravelService 处理
    private final TravelService travelService;

    // 健康检查接口,用来确认服务是否启动
    @GetMapping("/hello")
    public Result<String> hello() {
       Result<String> res =  new Result<>();
        return res.ok("你好，我是旅游AI助手后台");
    }

    // 旅游推荐接口:根据城市、天数、预算生成行程
    @PostMapping("/recommend")
    public Result<TravelRecommendVO> recommend(@Valid @RequestBody TravelRecommendDTO params) {
        Result<TravelRecommendVO> res = new Result<>();
        String city = params.getCity();
        Integer days = params.getDays();
        Double money = params.getMoney();
        System.out.println("接受参数："+ "城市-" + city + " | " + "天数-" + days + " | " + "预算-" + money);
        TravelRecommendVO travelRecommendVO = travelService.recommend(city, days, money);
        return res.ok(travelRecommendVO);
    }

    // 热门城市列表接口
    @GetMapping("/hotCities")
    public Result<List<String>> hotCities() {
        Result<List<String>> res =  new Result<>();
        List<String> list = new ArrayList<>();
        list.add("北京");
        list.add("上海");
        list.add("广州");
        list.add("深圳");
        list.add("成都");
        list.add("杭州");
        list.add("西安");
        list.add("重庆");
        return res.ok(list);
    }

    // 旅游问答接口:SSE 流式返回 AI 的回答
    @PostMapping(value = "/chat", produces = "text/event-stream")
    public SseEmitter chat(@Valid @RequestBody TravelChatDTO params){
        return travelService.chat(params.getMessage());
    }
}


