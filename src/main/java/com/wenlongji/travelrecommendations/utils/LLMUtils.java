package com.wenlongji.travelrecommendations.utils;

import okhttp3.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class LLMUtils {
    // LLM 相关的通用工具类:负责拼请求体、发 HTTP 请求、解析返回内容
    private String apiKey;
    private String baseUrl;
    private String model;
    private OkHttpClient client;
    private ObjectMapper objectMapper = new ObjectMapper();

    // 构造时初始化 HTTP 客户端(带超时设置)
    public LLMUtils(String apiKey, String baseUrl, String model){
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;

        this.client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
    }

    /*
    * 非流式输出，用作 旅游推荐 接口
    * */
    public String chatWithoutStream(String systemPrompt, String userPrompt) {
        String params = buildRequestBody(systemPrompt,userPrompt,false);
        Request req = new Request.Builder()
                .url(baseUrl + "/v1/chat/completions")
                .addHeader("Content-Type","application/json")
                .addHeader("Authorization","Bearer " + apiKey)
                .post(RequestBody.create(params, MediaType.parse("application/json; charset=utf-8")))
                .build();
        try(Response res = client.newCall(req).execute()) {
            if(!res.isSuccessful()){
                throw new IOException("LLM调用异常:" + res.code());
            }
            String resBody = res.body().string();
            return extractContent(resBody);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    /*
    * 流式输出，用作 旅游对话 接口
    * 通过回调把每一段内容实时返回,最终返回完整内容
    */
    public String chatWithStream(String systemPrompt, String userPrompt, Consumer<String> callback) {
        String params = buildRequestBody(systemPrompt, userPrompt,true);
        Request req = new Request.Builder()
                .url(baseUrl + "/v1/chat/completions")
                .addHeader("Content-Type","application/json")
                .addHeader("Authorization","Bearer " + apiKey)
                .addHeader("Accept", "text/event-stream")
                .post(RequestBody.create(params, MediaType.parse("application/json; charset=utf-8")))
                .build();
        // 记录完整的内容
        StringBuffer fullSB = new StringBuffer();

        try(Response res = client.newCall(req).execute()) {
            if(!res.isSuccessful()){
                throw new IOException("LLM调用异常:" + res.code());
            }
            // 逐行读取 SSE 流
            try(BufferedReader bfr =  new BufferedReader(new InputStreamReader(res.body().byteStream(), StandardCharsets.UTF_8))){
                String line;
                while((line = bfr.readLine()) != null){
                    if(line.startsWith("data:")) {
                        String data = line.substring(6);
                        if("[DONE]".equals(data)) {
                            break;
                        }
                        String content = parseStreamContent(data);
                        if(content != null && !content.isEmpty()) {
                            fullSB.append(content);
                            if( callback != null){
                                callback.accept(content);
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return fullSB.toString();
    }

    /*
    * 拼装发送给 LLM 的请求体 JSON
    * */
    public String buildRequestBody(String systemPrompt, String userPrompt, Boolean stream){
        List<Map<String, String>> messages = new ArrayList<>();
        if(systemPrompt != null && !systemPrompt.isEmpty()){
            Map<String, String> systemMsg = new LinkedHashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);
        }
        Map<String, String> userMsg = new LinkedHashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userPrompt);
        messages.add(userMsg);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("stream", stream);
        body.put("messages", messages);

        try {
            return objectMapper.writeValueAsString(body);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 从非流式返回的 JSON 中提取 AI 回答的文字
    private String extractContent(String resBody) throws IOException {
        JsonNode root = objectMapper.readTree(resBody);
        JsonNode choices = root.path("choices");
        if(choices.isArray() && choices.size() > 0){
            return choices.get(0).path("message").path("content").asText();
        }
        return "";
    }

    // 从流式返回的每一行 data 中提取这一段的文字
    private String parseStreamContent(String data) {
        try {
            JsonNode root = objectMapper.readTree(data);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode delta = choices.get(0).path("delta");
                return delta.path("content").asText("");
            }
        } catch (Exception e) {
            System.out.println("解析流式数据失败:{}" + e.getMessage());
        }
        return null;
    }
}
