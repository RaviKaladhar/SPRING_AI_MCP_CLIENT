package com.project.springAIClient.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.mcp.McpToolFilter;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class ChatClientConfig {
    @Bean
    @Primary
    ChatClient chatClient(ChatClient.Builder builder, ChatMemory memory) {
        return builder.defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build()).build();
    }

    @Bean
    ChatClient videoChatClient(ChatClient.Builder builder, ToolCallbackProvider mcpTools) {
        return builder.defaultTools(mcpTools.getToolCallbacks()).build();
    }

    @Bean
    McpToolFilter videoChatTools() {
        return (connection, tool) -> "searchCurrentVideo".equals(tool.name());
    }

    @Bean
    ThreadPoolTaskExecutor videoIngestionExecutor() {
        var executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(16);
        executor.setThreadNamePrefix("video-ingest-");
        return executor;
    }
}
