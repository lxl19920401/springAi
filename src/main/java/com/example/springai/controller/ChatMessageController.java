package com.example.springai.controller;

import com.example.springai.dto.ChatMessageReq;
import com.example.springai.entiry.ChatMessage;
import com.example.springai.service.ChatMessageService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class ChatMessageController {
    @Autowired
    ChatMessageService chatMessageService;

    @GetMapping("/chatMessage")
    public List<ChatMessage> chatMessage() {
        return chatMessageService.selectMessage();
    }

    @PostMapping("/addChatMessage")
    public Integer addChatMessage(@RequestBody ChatMessageReq res) {
        ChatMessage chatMessage = new ChatMessage();
        BeanUtils.copyProperties(res, chatMessage);
        return chatMessageService.addMessage(chatMessage);
    }

    @GetMapping("/deleChatMessage/{id}")
    public Integer deleChatMessage(@PathVariable Long id) {

        return chatMessageService.deleteMessageById(id);
    }

    @PostMapping("/updateChatMessage")
    public Integer updateChatMessage(@RequestBody ChatMessageReq res) {
        if (res.getId() == null) {
            return 0; // 或抛业务异常
        }
        ChatMessage chatMessage = new ChatMessage();

        BeanUtils.copyProperties(res, chatMessage);
        return chatMessageService.updateMessage(chatMessage);
    }

    public static class AnalyzeController {
    }
}
