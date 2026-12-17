package com.example.springai.config;

import com.example.springai.tools.WeatherTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AiConfig {

    // 注入你在 yml 里配置的 DeepSeek 的 Key
    @Value("${spring.ai.openai.api-key}")
    private String deepSeekApiKey;

    // 1. 默认纯净版（本地 Ollama）
    @Bean
    @Primary
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }

    // 2. 带记忆版（本地 Ollama）
    @Bean("memoryChatClient")
    public ChatClient memoryChatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return builder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    // 1. 工具天气调用（本地 Ollama）
    @Bean("toolchainClient")
    public ChatClient toolschatClient(ChatClient.Builder builder, WeatherTools weatherTools) {
        return builder
                .defaultTools(weatherTools)
                .build();
    }
    // 4. 临时切换：手动硬编码构建 DeepSeek
    @Bean("deepSeekChatClient")
    public ChatClient deepSeekChatClient(ChatMemory chatMemory) {
        // 手动指定 DeepSeek 的地址和 Key，完全不走 Spring 自动配置
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl("https://api.deepseek.com")
                .apiKey(deepSeekApiKey)
                .build();

        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model("deepseek-chat")
                        .temperature(0.7)
                        .build())
                .build();

        // 用我们手动建好的模型来构建 ChatClient
        return ChatClient.builder(chatModel)
                // 👇 核心：挂载你自定义的 DatabaseChatMemory
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}