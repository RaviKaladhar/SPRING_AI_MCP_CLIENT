# Spring AI MCP Client

This repository contains a Model Context Protocol (MCP) Client built with Java, Spring Boot, and Spring AI. It demonstrates how to build an AI application that dynamically connects to external tool servers, discovering capabilities and orchestrating bi-directional communication with an LLM (via Ollama).

This client connects to my [Spring AI MCP Server](https://github.com/RaviKaladhar/SPRING_AI_MCP_SERVER).

## Advanced Architecture
Instead of standard one-way API calls, this client supports complex, asynchronous MCP workflows:
* **Tool Orchestration:** Uses `ChatClient` and `ToolCallbackProvider` to allow the LLM to autonomously execute tools.
* **State Elicitation Handling:** When the server requests missing parameters mid-execution, this client intercepts the `@McpElicitation` request and provides the necessary state (designed to be easily wired into a UI form).
* **Advisors & Memory:** Implements `MessageChatMemoryAdvisor` to maintain conversational state and `TokenUsageAdvisor` for performance tracking.

## Tech Stack
* Java 21
* Spring Boot
* Spring AI
* Model Context Protocol (MCP) SDK
* Ollama (Local LLM Provider)

## How to Run Locally
1. Ensure Ollama is running locally with your preferred model.
2. Ensure the [Spring AI MCP Server](https://github.com/RaviKaladhar/SPRING_AI_MCP_SERVER) is actively running.
3. Clone the repository: `git clone https://github.com/RaviKaladhar/SPRING_AI_MCP_CLIENT.git`
4. Navigate into the project: `cd SPRING_AI_MCP_CLIENT`
5. Build and run: `mvn spring-boot:run`
6. Trigger the workflow via the exposed REST endpoints (e.g., `/api/chat`).
