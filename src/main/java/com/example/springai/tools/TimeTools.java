package com.example.springai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static java.time.LocalDateTime.now;

@Component
public class TimeTools {
    @Tool(description = "获取时间")
    public LocalDateTime getTime(){
        return now();
    }
}
