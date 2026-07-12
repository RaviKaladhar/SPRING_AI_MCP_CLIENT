package com.project.springAIClient.sampling;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.mcp.annotation.McpSampling;
import org.springframework.stereotype.Component;

@Component
public class McpServerSampling {

    Logger logger = LoggerFactory.getLogger(McpServerSampling.class);

    ChatModel chatModel;

    public McpServerSampling(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @McpSampling(clients = "spring-ai-mcp-server")
    McpSchema.CreateMessageResult sampling(McpSchema.CreateMessageRequest request) {
        String systemPrompt = "";
        String userPrompt = "";
        if (request.systemPrompt() != null && !request.systemPrompt().isEmpty()) {
            systemPrompt = request.systemPrompt();
        }

        logger.info("Sampling system prompt: " + systemPrompt);

        if (request.messages() != null && !request.messages().isEmpty()) {
            userPrompt = request.messages().stream().filter(
                    message -> message.role() == McpSchema.Role.USER &&
                            message.content() != null
            ).map(message -> ((McpSchema.TextContent)message.content()).text()).reduce("", (a, b) -> a + "\n" + b);
        }

        logger.info("Sampling user prompt: " + userPrompt);

        SystemMessage systemMessage = new SystemMessage(systemPrompt);

        UserMessage userMessage = new UserMessage(userPrompt);

        ChatResponse chatResponse = chatModel.call(new Prompt(systemMessage, userMessage));

        return McpSchema.CreateMessageResult.builder(McpSchema.Role.ASSISTANT, McpSchema.TextContent.builder(chatResponse.getResult().getOutput().getText()).build(), chatResponse.getMetadata().getModel()).build();
    }
}
