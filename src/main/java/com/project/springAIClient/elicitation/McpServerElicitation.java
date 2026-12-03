package com.project.springAIClient.elicitation;

import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.mcp.annotation.McpElicitation;
import org.springframework.stereotype.Component;

@Component
public class McpServerElicitation {

    Logger logger = LoggerFactory.getLogger(McpServerElicitation.class);

    @McpElicitation(clients = "spring-ai-mcp-server")
    public McpSchema.ElicitResult mcpElicitation(McpSchema.ElicitRequest elicitRequest) {
        logger.info("Declining elicitation: interactive input is not supported");
        return McpSchema.ElicitResult.builder(McpSchema.ElicitResult.Action.DECLINE).build();
    }
}
