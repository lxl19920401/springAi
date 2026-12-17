package com.example.springai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/ai/vision")
public class VisionController {

    private final ChatClient visionClient;

    // 注入基础的 OllamaChatModel
    @Autowired
    public VisionController(OllamaChatModel chatModel) {
        // 手动构建一个专门用于视觉的 ChatClient，并默认覆盖模型为 qwen2.5vl:3b
        this.visionClient = ChatClient.builder(chatModel)
                .defaultOptions(OllamaChatOptions.builder()
                        .model("qwen2.5vl:3b") // 这里指定视觉模型
                        .temperature(0.7)
                        .build())
                .build();
    }

    /**
     * 测试多模态视觉识别
     * @param file 上传的图片
     * @return AI 的识别结果
     */
    @PostMapping(value = "/describe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String describeImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return "请上传一张图片！";

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return "请上传正确的图片格式！";
        }

        try {
            // 👇 核心技巧：在 Lambda 外面先把 InputStream 转成框架绝对认的 Resource 对象
            // 这样就不用把会抛异常的代码写在 Lambda 里面了
            org.springframework.core.io.Resource imageResource = new org.springframework.core.io.InputStreamResource(file.getInputStream());

            return visionClient.prompt()
                    .user(userSpec -> userSpec
                            .text("请详细描述这张图片的内容，如果图片里有文字，请提取出来。")
                            // 👇 这里直接传入 Resource
                            .media(MediaType.parseMediaType(contentType), imageResource)
                    )
                    .call()
                    .content();
        } catch (IOException e) {
            e.printStackTrace();
            return "❌ 读取图片失败：" + e.getMessage();
        }
    }
}