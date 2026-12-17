package com.example.springai.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.example.springai.entiry.ChatMessage;

import java.util.List;
;

public interface ChatMessageService extends IService<ChatMessage> {
    public List<ChatMessage> selectMessage();

    public int addMessage(ChatMessage chatMessage);

    public int updateMessage(ChatMessage chatMessage);

    public int deleteMessageById(Long id);

    public List<ChatMessage> getLastMessages(Long conversationId,Integer lastN);
}
