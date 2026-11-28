package com.example.lc4j;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;

import java.time.Duration;

/**
 * LangChain4j 教程(1)-ChatModel
 * 对应视频：LangChain4j教程(1)-ChatModel
 *
 * 最低级用法：直接创建模型对象，一问一答。
 * 阿里云百炼（DashScope）提供 OpenAI 兼容接口，
 * 所以用 langchain4j-open-ai 的实现，把 baseUrl 指向百炼即可。
 */
public class ChatModelDemo {

    /** 从环境变量 DASHSCOPE_API_KEY 读 Key；读不到就尝试项目根目录的 apikey.txt */
    public static String apiKey() {
        String key = System.getenv("DASHSCOPE_API_KEY");
        if (key != null && !key.isBlank()) return key.trim();
        try {
            java.nio.file.Path p = java.nio.file.Path.of("apikey.txt");
            if (java.nio.file.Files.exists(p)) {
                return java.nio.file.Files.readString(p).trim();
            }
        } catch (Exception ignored) { }
        throw new IllegalStateException("没有找到 API Key：请设置环境变量 DASHSCOPE_API_KEY，或在项目根目录放 apikey.txt");
    }

    public static ChatModel createModel() {
        return OpenAiChatModel.builder()
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .apiKey(apiKey())
                .modelName("qwen-plus")          // 通义千问 qwen-plus；免费档可用 qwen-flash
                .temperature(0.7)
                .timeout(Duration.ofSeconds(60))
                .build();
    }

    public static void main(String[] args) {
        ChatModel model = createModel();

        // 1. 最简单的调用：一句话进，一句话出
        String answer = model.chat("用一句话介绍什么是大语言模型");
        System.out.println("【一问一答】" + answer);

        // 2. 带对话历史的调用（模型本身无状态，多轮要自己把历史带上）
        var resp = model.chat(
                dev.langchain4j.data.message.SystemMessage.from("你叫小明。"),
                dev.langchain4j.data.message.UserMessage.from("你叫什么名字？")
        );
        System.out.println("【多轮对话】" + resp.aiMessage().text());

        // 3. 流式输出（打字机效果，逐段返回）
        System.out.println("【流式输出】");
        OpenAiStreamingChatModel streamingModel = OpenAiStreamingChatModel.builder()
                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                .apiKey(apiKey())
                .modelName("qwen-plus")
                .build();
        streamingModel.chat("从 1 数到 5，每个数字一行", new dev.langchain4j.model.chat.response.StreamingChatResponseHandler() {
            @Override
            public void onPartialResponse(String token) {
                System.out.print(token);
            }

            @Override
            public void onCompleteResponse(dev.langchain4j.model.chat.response.ChatResponse response) {
                System.out.println("\n【流式输出结束】");
            }

            @Override
            public void onError(Throwable error) {
                System.err.println("流式调用出错：" + error.getMessage());
            }
        });
        // 流式回调是异步的，等它打完再退出
        try { Thread.sleep(15000); } catch (InterruptedException ignored) { }
    }
}
