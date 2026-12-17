package com.example.springai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class DeepController {
    @Autowired
    @Qualifier("deepSeekChatClient")// 👈 指定用带记忆的那个
    private ChatClient chatClient;

    @GetMapping("/test-deepseek")
    public String testDeepseek(){
        return chatClient.prompt()
                .user("你是谁")
                .call()
                .content();
    }
}
