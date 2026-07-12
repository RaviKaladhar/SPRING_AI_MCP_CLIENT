package com.project.springAIClient.elicitation;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpElicitation;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@Component
public class McpServerElicitation {

    Logger logger = LoggerFactory.getLogger(McpServerElicitation.class);

    @McpElicitation(clients = "spring-ai-mcp-server")
    public McpSchema.ElicitResult mcpElicitation(McpSchema.ElicitRequest elicitRequest) {
        if (elicitRequest.message() != null && !elicitRequest.message().isEmpty()) {
            // As we don't have UI linked here, we are hard-coding or else we can show some user form to fill the fields and send back to server to complete tool execution.
            HashMap<String, Object> responseMap = new HashMap<>();
            responseMap.put("contactPhone", "+1-123-456-7890");
            responseMap.put("severity", "MEDIUM");
            return McpSchema.ElicitResult.builder(McpSchema.ElicitResult.Action.ACCEPT).content(responseMap).build();
        } else {
            logger.info("Elicitation request has no message content.");
            return McpSchema.ElicitResult.builder(McpSchema.ElicitResult.Action.DECLINE).build();
        }
    }
}
