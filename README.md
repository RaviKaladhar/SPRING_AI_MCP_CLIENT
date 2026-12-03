# Video Q&A client

This Java service exposes the video REST API at `http://localhost:8081/api/videos`.
It saves uploads, tracks processing status, streams the original video, and
connects Gemma to the MCP transcript search tool.

The [React frontend](https://github.com/RaviKaladhar/SPRING_AI_MCP_FRONTEND)
calls this API for upload, status, chat, and playback.

Start Ollama, Qdrant, and the MCP server first, following the
[server setup guide](https://github.com/RaviKaladhar/SPRING_AI_MCP_SERVER#readme).
Both Java services must see the same upload directory (`~/video-rag-storage`
by default).

From this directory, run `./gradlew bootRun` or `mvn spring-boot:run` with Java 21.
