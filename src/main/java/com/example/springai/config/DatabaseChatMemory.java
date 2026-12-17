package com.example.springai.config;

import com.example.springai.entiry.ChatMessage;
import com.example.springai.service.ChatMessageService;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
@Component //
public class DatabaseChatMemory implements ChatMemory {
    
    private ChatMessageService chatMessageService;

    public DatabaseChatMemory(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    @Override
    public void add(String conversationId, List<Message> messages) {
        for (Message message : messages) {
            ChatMessage dbMessage = new ChatMessage();
            dbMessage.setContent(message.getText());
            dbMessage.setConversationId(Long.parseLong(conversationId));
            dbMessage.setType(message.getMessageType().getValue());
            chatMessageService.addMessage(dbMessage);
        }
    }

    @Override
    public List<Message> get(String conversationId) {
        List<ChatMessage> dbMessages = chatMessageService.getLastMessages(Long.parseLong(conversationId), 10);
        List<Message> messages = new ArrayList<>();
        for (ChatMessage dbMessage : dbMessages) {
            if ("user".equals(dbMessage.getType())) {
                messages.add(new UserMessage(dbMessage.getContent()));
            } else if ("assistant".equals(dbMessage.getType())) {
                messages.add(new AssistantMessage(dbMessage.getContent()));
            }
        }
        return messages;
    }

    @Override
    public void clear(String conversationId) {
        // 删库逻辑
    }
}
