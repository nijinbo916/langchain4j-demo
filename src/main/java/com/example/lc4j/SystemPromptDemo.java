package com.example.lc4j;

import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;

/**
 * LangChain4j 教程(2)-系统提示词与多模态
 * 对应视频：LangChain4j教程(2)-系统提示词与多模态
 *
 * 1) 系统提示词 SystemMessage：给模型设定人设、规则，对用户不可见
 * 2) 多模态：一条 UserMessage 里混排文字 + 图片（ vision 模型 qwen-vl-plus ）
 */
public class SystemPromptDemo {

    public static void main(String[] args) {
        ChatModel model = ChatModelDemo.createModel();

        /* ---------- 1. 系统提示词：设定人设 ---------- */
        ChatResponse resp = model.chat(
                SystemMessage.from("你是一个只会说文言文的助手，无论用户问什么，都用文言文回答，不超过 20 字。"),
                UserMessage.from("今天天气怎么样？")
        );
        System.out.println("【系统提示词】" + resp.aiMessage().text());

        /* ---------- 2. 多模态：文 + 图一起发给视觉模型 ---------- */
        ChatModel visionModel = OpenAiChatModelHolder.create("qwen3-vl-plus");
        ChatResponse visionResp = visionModel.chat(
                UserMessage.from(
                        TextContent.from("请用一句话描述这张图片的内容"),
                        ImageContent.from("https://dashscope.oss-cn-beijing.aliyuncs.com/images/dog_and_girl.jpeg")
                )
        );
        System.out.println("【多模态】" + visionResp.aiMessage().text());
    }

    /** 单独建一个视觉模型实例（modelName 不同） */
    static class OpenAiChatModelHolder {
        static ChatModel create(String modelName) {
            return dev.langchain4j.model.openai.OpenAiChatModel.builder()
                    .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1")
                    .apiKey(ChatModelDemo.apiKey())
                    .modelName(modelName)
                    .timeout(java.time.Duration.ofSeconds(60))
                    .build();
        }
    }
}
