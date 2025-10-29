package com.chatbot.openAI;

import com.chatbot.openAI.ChatRequest;
import com.chatbot.openAI.ChatResponse;
import com.chatbot.openAI.OpenAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final OpenAiService openAiService;

    @Autowired
    public ChatController(OpenAiService openAiService) {
        this.openAiService = openAiService;
    }

    @PostMapping
    public Mono<ResponseEntity<ChatResponse>> chat(@RequestBody ChatRequest request) {
        return openAiService.sendMessage(request.getMessage())
                .map(resp -> ResponseEntity.ok(resp));
    }

}
