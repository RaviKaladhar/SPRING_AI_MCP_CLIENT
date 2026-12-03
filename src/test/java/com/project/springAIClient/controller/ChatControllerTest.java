package com.project.springAIClient.controller;

import com.project.springAIClient.dto.ChatRequest;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatControllerTest {
    @Test
    void returnsModelAnswer() {
        var client = mock(ChatClient.class);
        var prompt = mock(ChatClient.ChatClientRequestSpec.class, RETURNS_SELF);
        var call = mock(ChatClient.CallResponseSpec.class);
        when(client.prompt("Hello")).thenReturn(prompt);
        when(prompt.call()).thenReturn(call);
        when(call.content()).thenReturn("Hi!");
        assertEquals("Hi!", new ChatController(client).chat(new ChatRequest("Hello", "alice")).getBody().getResponse());
    }
}
