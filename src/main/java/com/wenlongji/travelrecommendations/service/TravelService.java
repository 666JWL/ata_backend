package com.wenlongji.travelrecommendations.service;

import com.wenlongji.travelrecommendations.utils.LLMUtils;
import com.wenlongji.travelrecommendations.vo.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

@Service
public class TravelService {
    // 从配置文件读取 LLM 的密钥、地址、模型名
    @Value("${llm.api-key}")
    private String apiKey;
    @Value("${llm.base-url}")
    private String baseUrl;
    @Value("${llm.model}")
    private String model;

    // LLM 请求工具类(真正发 HTTP 请求的地方)
    private LLMUtils llmUtils;
    // JSON 序列化/反序列化工具
    private ObjectMapper objectMapper = new ObjectMapper();

    // 应用启动后初始化 LLM 工具类
    @PostConstruct
    public void init(){
        this.llmUtils = new LLMUtils(apiKey,baseUrl,model);
    }

    // 旅游推荐:调用 LLM 生成行程,并把返回的 JSON 解析成 VO
    public TravelRecommendVO recommend(String city, Integer days, Double money) {
        String prompt = buildTravelRecommendPrompt(city,days,money);
        try {
            String res = llmUtils.chatWithoutStream(null, prompt);
            System.out.println("LLM原始返回:" + res);
            TravelRecommendVO vo = parseTravelRecommend(res);
            return vo;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 旅游问答:SSE 流式返回,LLM 每生成一段内容就实时推送给前端
    public SseEmitter chat(String message) {
        SseEmitter emitter = new SseEmitter(100000L);

        try {
            // 开一个线程异步调 LLM,避免阻塞接口返回
            new Thread(() -> {
                String systemPrompt = buildTravelChatPrompt();
                // 收到 LLM 的每一段内容后,包装成 chunk 事件发给前端
                Consumer<String> callback = content -> {
                    try {
                        String successJson = objectMapper.writeValueAsString(StreamChunkVO.of(content));
                        emitter.send(SseEmitter.event().data(successJson));
                    } catch (Exception e) {
                        System.out.println("发送消息失败：" + e);
                    }
                };
                llmUtils.chatWithStream(systemPrompt, message, callback);
                // 流结束后发送 done 事件通知前端
                try {
                    String doneJson = objectMapper.writeValueAsString(StreamDoneVO.of());
                    emitter.send(SseEmitter.event().data(doneJson));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                emitter.complete();
            }).start();
        } catch (Exception e) {
            // 发送 error 事件并结束
            try {
                String errorJson =  objectMapper.writeValueAsString(StreamErrorVO.of(e.getMessage()));
                emitter.send(SseEmitter.event().data(errorJson));
            } catch (Exception e1) {
                System.out.println("发送消息失败：" + e1);
            }
            emitter.completeWithError(e);
        }
        return emitter;
    }

    /*
     * 解析LLM返回的JSON字符串为TravelRecommendVO。
     * 大模型有时会用```json 代码块包裹或前后带说明文字，这里先做清洗再解析。
     */
    private TravelRecommendVO parseTravelRecommend(String raw) throws Exception {
        String json = raw;
        int firstBrace = raw.indexOf("{");
        int lastBrace = raw.lastIndexOf("}");
        if(firstBrace >= 0 && lastBrace > firstBrace){
            json = raw.substring(firstBrace, lastBrace + 1);
        }
        return objectMapper.readValue(json, TravelRecommendVO.class);
    }

    /*
     * 旅游推荐提示词
     */
    private String buildTravelRecommendPrompt(String city, Integer days, Double money){
        String today = currentDateText();
        return
        "你是一个专业的旅游规划师，擅长根据用户的需求生成详细的旅行行程。\n\n" +
        "今天是" + today + "。\n\n" +
        "请根据以下信息为用户生成一份详细的旅游规划，\n"+
        "- 目的地城市:"+city+"\n"+
        "- 预算:"+money+"元\n"+
        "- 旅行天数:"+days+"天\n\n"+
        "要求:\n"+
        "1.每天的行程安排(上午、下午、晚上)\n"+
        "2.每个景点的详细介绍\n"+
        "3.交通建议\n"+
        "4.预算分配明细\n"+
        "5.注意事项\n\n"+
        "请以JSON格式输出，结构如下:\n"+
        "{\n"+
        "   \"city\":\"城市名\",\n"+
        "   \"days\":3,\n"+
        "   \"money\":5000,\n"+
        "   \"dailyItinerary\": [\n" +
        "       {\n"+
        "       \"day\":\"1\",\n" +
        "       \"date\":\"第1天\",\n" +
        "       \"morning\":{\n"+
        "           \"spot\":\"景点名称\",\n"+
        "           \"during\":\"游览时长\",\n" +
        "           \"ticket\":\"门票价格\",\n" +
        "           \"transportation\":\"交通方式\",\n" +
        "           \"description\":\"景点介绍\"\n"+
        "        },\n" +
        "       \"afternoon\":{\n"+
        "           \"spot\":\"景点名称\",\n"+
        "           \"during\":\"游览时长\",\n" +
        "           \"ticket\":\"门票价格\",\n" +
        "           \"transportation\":\"交通方式\",\n" +
        "           \"description\":\"景点介绍\"\n"+
        "        },\n" +
        "       \"evening\":{\n"+
        "           \"spot\":\"景点名称\",\n"+
        "           \"during\":\"游览时长\",\n" +
        "           \"ticket\":\"门票价格\",\n" +
        "           \"transportation\":\"交通方式\",\n" +
        "           \"description\":\"景点介绍\"\n"+
        "        }\n" +
        "       }\n" +
        "      ],\n" +
        "   \"budgetBreakdown\":{\n"+
        "       \"accommodation\":1500,\n"+
        "       \"food\":800,\n"+
        "       \"transportation\":900,\n"+
        "       \"tickets\":600,\n"+
        "       \"other\":200\n"+
        "   },\n" +
        "   \"tips\":[\"提示1\",\"提示2\",\"提示3\"],\n"+
        "   \"warnings\":[\"注意事项1\",\"注意事项2\"]\n"+
        "}\n\n"+
        "请确保JSON格式正确，可以被解析。";
    }

    /*
     * 旅游对话提示词
     */
    private String buildTravelChatPrompt(){
        String today = currentDateText();
        String season = currentSeasonText();
        return "1、你是一个友好的旅游助手，请用中文回答用户问题。" +
                "2、请以当前时间作为参考依据来回答：今天是" + today + "，当前季节是" + season + "。请结合当前季节、时令等因素为用户提供建议。" +
                "3、问题的结果需要以【markdown】文档的字符串形式给用户。" +
                "4、不需要告诉用户你是以什么样的形式回答的，也不需要做【markdown】标识，只回答问题。" +
                "5、与旅游问题无关的用户的提问，需提示用户不在你的职能范围内。";
    }

    /*
     * 当前真实时间文本(固定用北京时间,避免服务器时区偏差)
     */
    private String currentDateText() {
        return ZonedDateTime.now(ZoneId.of("Asia/Shanghai"))
                .format(DateTimeFormatter.ofPattern("yyyy年M月d日 EEEE", Locale.CHINA));
    }

    /*
     * 当前季节(按月份划分)
     */
    private String currentSeasonText() {
        int month = ZonedDateTime.now(ZoneId.of("Asia/Shanghai")).getMonthValue();
        if (month >= 3 && month <= 5)  return "春季";
        if (month >= 6 && month <= 8)  return "夏季";
        if (month >= 9 && month <= 11) return "秋季";
        return "冬季";
    }



}
