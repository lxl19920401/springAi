package com.example.springai.controller;

import com.example.springai.service.RagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/ai/rag")
public class RagController {

    @Autowired
    private RagService ragService;

    /**
     * 上传文件到知识库
     * 注意：前端请求必须是 POST，且格式为 multipart/form-data
     */
    @PostMapping("/upload")
    public String uploadDocument(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return "❌ 上传失败：文件不能为空";
        }

        // 简单校验一下文件后缀
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.endsWith(".txt")) {
            return "❌ 目前仅支持 .txt 格式的文件";
        }

        try {
            // 调用 Service 层处理
            int chunkCount = ragService.processAndSaveDocument(file);
            return "✅ 上传成功！文件已被切分为 " + chunkCount + " 个文本块并存入向量数据库。";
        } catch (IOException e) {
            e.printStackTrace();
            return "❌ 读取文件失败：" + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace();
            return "❌ 存入向量库失败：" + e.getMessage();
        }
    }

    @GetMapping("/ask")
    public String askQuestion(@RequestParam String question){
        return ragService.askQuestion(question);
    }
}