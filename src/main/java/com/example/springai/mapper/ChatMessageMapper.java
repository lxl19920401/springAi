package com.example.springai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springai.entiry.ChatMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {
    List<ChatMessage> selectMessage();

    int addMessage(ChatMessage chatMessage);

    int updateMessage(ChatMessage chatMessage);

    int deleteMessageById(Long id);

    public List<ChatMessage> getLastMessages(@Param("conversationId") Long conversationId,  @Param("lastN") Integer lastN);
}
