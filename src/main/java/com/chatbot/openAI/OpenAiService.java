package com.chatbot.openAI;

import com.chatbot.openAI.ChatResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.util.*;

@Service
public class OpenAiService {

    private final WebClient webClient;
    private final String model;

    public OpenAiService(@Value("${openai.api.key}") String apiKey,
                         @Value("${openai.api.url}") String apiUrl,
                         @Value("${openai.model}") String model) {

        this.model = model;
        this.webClient = WebClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public Mono<ChatResponse> sendMessage(String userMessage) {
        // build request payload as required by Chat Completions
        Map<String, Object> payload = new HashMap<>();
        payload.put("model", model);

        // messages array with a single user message
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String,String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);

        payload.put("messages", messages);
        payload.put("max_tokens", 800); // adjust as needed

        return webClient.post()
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    // response structure: choices[0].message.content (typical)
                    try {
                        List<Map<String,Object>> choices = (List<Map<String,Object>>) response.get("choices");
                        if (choices != null && !choices.isEmpty()) {
                            Map<String,Object> first = choices.get(0);
                            Object messageObj = first.get("message");
                            if (messageObj instanceof Map) {
                                String content = (String) ((Map) messageObj).get("content");
                                return new ChatResponse(content);
                            }
                            // fallback: check "text" field (older completions)
                            Object text = first.get("text");
                            if (text != null) {
                                return new ChatResponse(text.toString());
                            }
                        }
                    } catch (Exception e) {
                        // ignore and fallthrough
                    }
                    return new ChatResponse("Sorry, no response from OpenAI.");
                });
    }
}
