package com.example.springai.controller;

import com.example.springai.dto.IdCardInfo;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class IdCardController {

    // 👈 这里直接注入，默认就是无记忆的纯净版 ChatClient
    @Autowired
    private ChatClient chatClient;

    @PostMapping("/extractIdCard")
    public IdCardInfo extractIdCard(@RequestParam String ocrText) {
        // 用 Prompt 模板稍微引导一下模型
        String prompt = """
                你是一个专业的信息提取助手。
                请从以下身份证 OCR 文本中提取关键信息。
                如果没有找到某字段，请将该字段留空。
                
                文本如下：
                ---
                %s
                ---
                
                【强制要求】
                1. 必须只输出标准的 JSON 格式！
                2. 必须以 { 开头，以 } 结尾！
                3. 绝对不要输出任何 markdown 标记（如 ```json），绝对不要输出任何解释性文字！
                """.formatted(ocrText);
        try {
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .entity(IdCardInfo.class);
        } catch (Exception e) {
            // 第一次解析失败，再试一次
            System.err.println("首次解析失败，尝试重试: " + e.getMessage());
            try {
                return chatClient.prompt()
                        .user(prompt)
                        .call()
                        .entity(IdCardInfo.class);
            } catch (Exception ex) {
                // 重试仍失败，返回空对象兜底
                return new IdCardInfo("", "", "", "", "", "", "");
            }
        }
    }
}