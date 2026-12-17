package com.example.springai.controller;

import com.example.springai.dto.Invoice;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class InvoiceController {

    @Autowired
    private ChatClient chatClient; // 默认纯净版

    @PostMapping("/extractInvoice")
    public Invoice extractInvoice(@RequestParam String ocrText) {
        // 构建提示词：强烈要求模型只提取信息，不要废话
        String prompt = """
                你是一个专业的财务发票信息提取助手。
                请从以下发票 OCR 文本中提取关键信息。
                如果文本中没有对应的信息，请将字符串设为空，数字设为 0。
                文本如下：
                ---
                %s
                ---
                请严格按照 JSON 格式返回，不要输出任何额外的解释。
                """.formatted(ocrText);

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(Invoice.class);
    }
}