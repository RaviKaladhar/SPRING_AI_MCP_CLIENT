package com.project.springAIClient.config;

import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.mcp.annotation.McpLogging;
import org.springframework.ai.mcp.annotation.McpProgress;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

@Component
public class McpServerLoggingAndProgressTracking {

    Logger logger = Logger.getLogger(McpServerLoggingAndProgressTracking.class.getName());

    @McpLogging(clients = {"spring-ai-mcp-server"})
    public void serverLogs(McpSchema.LoggingLevel level, String source, String message) {
        logger.info("Logging level: " + level.name() + " source: " + source + " message: " + message);
    }

    @McpProgress(clients = "spring-ai-mcp-server")
    public void progressLogs(McpSchema.ProgressNotification progressNotification) {
        logger.info( "request progress percentage: " + progressNotification.progress() + " for progressToken: " + progressNotification.progressToken() + " and the message: " + progressNotification.message());
    }
}
