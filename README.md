# langchain4j-demo

第十一次课（11-27）新增任务：LangChain4j 教程 (1)(2)(3) 学习代码。

## 对应视频

| 演示类 | 视频 | 内容 |
| --- | --- | --- |
| `ChatModelDemo` | 教程(1)-ChatModel | 最低级 API：一问一答、多轮对话、流式输出 |
| `SystemPromptDemo` | 教程(2)-系统提示词与多模态 | `SystemMessage` 设定人设；文字+图片混排发给视觉模型 |
| `AiServiceDemo` | 教程(3)-AiService接口 | 高级 API：接口式开发、`@SystemMessage`/`@UserMessage` 模板、结构化输出 |

## 模型接入

用 **阿里云百炼（DashScope）** 的 OpenAI 兼容接口（`compatible-mode/v1`），
所以直接用 `langchain4j-open-ai` 实现，把 `baseUrl` 指向百炼即可，无需专用 SDK。

| 用途 | 模型 |
| --- | --- |
| 对话/翻译/结构化输出 | `qwen-plus` |
| 图片理解（多模态） | `qwen3-vl-plus` |

## 怎么运行

API Key 二选一：

1. 设置环境变量：`set DASHSCOPE_API_KEY=你的key`
2. 在项目根目录放一个 `apikey.txt`，内容只有 Key（已被 .gitignore 忽略，不会上传）

然后：

```bash
mvn compile
# 运行教程(1)
mvn exec:java -Dexec.mainClass=com.example.lc4j.ChatModelDemo -Dexec.cleanupDaemonThreads=false
# 运行教程(2)
mvn exec:java -Dexec.mainClass=com.example.lc4j.SystemPromptDemo -Dexec.cleanupDaemonThreads=false
# 运行教程(3)
mvn exec:java -Dexec.mainClass=com.example.lc4j.AiServiceDemo -Dexec.cleanupDaemonThreads=false
```

（exec 插件第一次运行会自动下载）

## 依赖版本

- langchain4j / langchain4j-open-ai：1.19.0（Maven Central GA）
- JDK 17+
