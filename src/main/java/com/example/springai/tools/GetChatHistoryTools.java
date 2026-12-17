package com.example.springai.tools;

//查询聊天记录。 “帮我查一下会话 1234 最近聊了什么，总结一下。”

import com.example.springai.entiry.ChatMessage;
import com.example.springai.service.ChatMessageService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GetChatHistoryTools {
    @Autowired
    ChatMessageService chatMessageService;
    @Tool(description = "查询特定 conversationId 的最近几条聊天记录")
    public String getChatHistory( @ToolParam(description = "会话 conversationId，例如：1234") Long conversationId) {
        List<ChatMessage> list = chatMessageService.getLastMessages(conversationId, 20);
        if (list == null || list.isEmpty()) return "该会话没有任何聊天记录。";

        // 把 JSON 转成一段可读的对话文本
        StringBuilder sb = new StringBuilder();
        for (ChatMessage msg : list) {
            sb.append(msg.getType()).append(": ").append(msg.getContent()).append("\n");
        }
        return sb.toString();
    }
}
