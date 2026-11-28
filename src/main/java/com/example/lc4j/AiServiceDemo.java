package com.example.lc4j;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * LangChain4j 教程(3)-AiService 接口
 * 对应视频：LangChain4j教程(3)-AiService接口
 *
 * AiService 是 langchain4j 的高级 API：
 * 只定义一个接口，框架在运行时生成实现类，
 * 把"组装 SystemMessage / UserMessage、调模型、解析返回"这些模板代码全部省掉。
 */
public class AiServiceDemo {

    /* 1. 最简单的 AiService：方法签名即提示词 */
    interface Translator {
        @SystemMessage("你是专业翻译，把用户输入翻译成{{target}}，只输出译文。")
        @UserMessage("{{text}}")
        String translate(@V("target") String target, @V("text") String text);
    }

    /* 2. 返回结构化对象：框架自动把回答解析成 Java 对象 */
    record MovieReview(String title, int score, String summary) { }

    interface Reviewer {
        @SystemMessage("你是影评人，根据描述给出打分（1-10）和一句话总结。")
        @UserMessage("电影描述：{{desc}}")
        MovieReview review(@V("desc") String desc);
    }

    public static void main(String[] args) {
        ChatModel model = ChatModelDemo.createModel();

        /* ---------- 1. 翻译服务 ---------- */
        Translator translator = AiServices.create(Translator.class, model);
        String result = translator.translate("英文", "人生苦短，及时行乐");
        System.out.println("【AiService 翻译】" + result);

        /* ---------- 2. 结构化输出：直接拿到 Java record ---------- */
        Reviewer reviewer = AiServices.create(Reviewer.class, model);
        MovieReview review = reviewer.review("一只机器人和人类女孩跨越百年的友谊");
        System.out.println("【AiService 结构化】title=" + review.title()
                + " score=" + review.score()
                + " summary=" + review.summary());
    }
}
