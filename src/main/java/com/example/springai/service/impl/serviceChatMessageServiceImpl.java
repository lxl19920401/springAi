package com.example.springai.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.example.springai.entiry.ChatMessage;
import com.example.springai.mapper.ChatMessageMapper;
import com.example.springai.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class serviceChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {
   @Autowired
   ChatMessageMapper chatMessageMapper;
    @Override
    public List<ChatMessage> selectMessage() {
        return chatMessageMapper.selectMessage();
    }

    @Override
    public int addMessage(ChatMessage chatMessage) {
        return chatMessageMapper.addMessage(chatMessage);
    }

    @Override
    public int updateMessage(ChatMessage chatMessage) {
        return chatMessageMapper.updateMessage(chatMessage);
    }

    @Override
    public int deleteMessageById(Long id) {
        return chatMessageMapper.deleteMessageById(id);
    }

    @Override
    public List<ChatMessage> getLastMessages(Long conversationId, Integer lastN) {
        return chatMessageMapper.getLastMessages(conversationId,lastN);
    }
}
