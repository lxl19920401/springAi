package com.example.springai.dto;

import lombok.Data;

@Data
public class ChatMessageReq {
    private Long id;
    private Long conversationId;
    private String content;
    private String type;
}
