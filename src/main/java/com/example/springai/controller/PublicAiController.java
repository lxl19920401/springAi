package com.example.springai.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class PublicAiController {
    @Autowired
    private ChatClient chatClient;

    //普通对话
    @GetMapping("/chatAi")
    public String chatAi() {
        return chatClient.prompt()
                .user("你是谁")
                .call()
                .content();
    }

    //普通流式对话
   @GetMapping(value = "/chatAiFlex", produces = "text/event-stream;charset=UTF-8")
    public Flux<String> chatAiFlex(@RequestParam String message, HttpServletResponse response) {
       // 提前设置编码，最终头会带上 charset=UTF-8
        return chatClient.prompt()
                .user(message)
                .stream()
                .content();
    }
}
