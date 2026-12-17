package com.example.springai.controller;

import com.example.springai.entiry.ChatMessage;
import com.example.springai.mapper.ChatMessageMapper;
import com.example.springai.service.ChatMessageService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class ChatAiController {


    @Autowired
    private ChatMessageService chatMessageService;
    @Autowired
    @Qualifier("memoryChatClient")// 👈 指定用带记忆的那个
    private ChatClient chatClient;




    //记忆对话
    @GetMapping("/chatAiMemory")
    public String chatAiMemory(@RequestParam String message,
                               @RequestParam Long conversationId) {


        return chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,conversationId))
                .call()
                .content();
    }
    //流式对话
    @GetMapping(value = "/chatAiMemoryFlux", produces = "text/event-stream;charset=UTF-8")
    public Flux<String> chatAiMemoryFlux(@RequestParam String message,
                                         @RequestParam String conversationId) {
        return chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,conversationId))
                .stream()
                .content();
    }
}
