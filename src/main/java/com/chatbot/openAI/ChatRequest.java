package com.chatbot.openAI;

public class ChatRequest {
    private String message;
    // optional: conversationId, userId, etc.

    public ChatRequest() {}

    public ChatRequest(String message) { this.message = message; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
