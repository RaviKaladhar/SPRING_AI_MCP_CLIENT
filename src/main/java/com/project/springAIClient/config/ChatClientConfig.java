package com.project.springAIClient.config;

import com.project.springAIClient.advisor.TokenUsageAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Configuration
public class ChatClientConfig {
    @Bean
    public ChatClient chatMemoryRAGChatClient(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory, ToolCallbackProvider toolCallbackProvider) {
        MessageChatMemoryAdvisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();
        SimpleLoggerAdvisor simpleLoggerAdvisor = new SimpleLoggerAdvisor();
        TokenUsageAdvisor tokenUsageAdvisor = new TokenUsageAdvisor();
        return chatClientBuilder
                .defaultTools(toolCallbackProvider)
                .defaultToolContext(Map.of("progressToken", UUID.randomUUID().toString()))
                .defaultOptions(OllamaChatOptions.builder().temperature(0.7).topK(3))
                .defaultAdvisors(List.of(simpleLoggerAdvisor, tokenUsageAdvisor, memoryAdvisor)).build();
    }
}
