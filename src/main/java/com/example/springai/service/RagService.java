package com.example.springai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class RagService {
    @Autowired
    ChatClient chatClient;//注入你纯净版的 ChatClient (默认无记忆的)
    @Autowired
    private VectorStore vectorStore;
    /**
     * 解析上传txt上传到向量库
     */
    public int processAndSaveDocument(MultipartFile file) throws IOException {
        //1把上传的MultipartFile转为Resource
        ByteArrayResource resource = new ByteArrayResource(file.getBytes()){
            public String getFileName(){
                return file.getOriginalFilename();
            }
        };
        //2使用纯文本读取器读数
        TextReader textReader  = new TextReader(resource);

        //3获取原始文档
        List<Document> rawDocuments = textReader.get();
        // 4. 关键一步：对大文本进行切片 (Chunking)
        // 如果不切片，直接丢给向量库，一段长文本的向量会失去细节，检索效果极差。
        // TokenTextSplitter 会根据大模型的 token 数量自动切分。

        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> chunkedDocuments = splitter.apply(rawDocuments);

        // 为每个切片添加自定义元数据
        for (Document doc : chunkedDocuments) {
            // 把业务字段塞进 metadata（底层会转成 jsonb 存入数据库） userId 根据业务需求动态插入 可以自定义业务字段
            doc.getMetadata().put("fileName", file.getOriginalFilename());
//            doc.getMetadata().put("uploadUserId", userId);
            doc.getMetadata().put("uploadTime", System.currentTimeMillis());
        }


        // 5. 存入向量库（Spring AI 会自动调用 bge-m3 把文本变成 1024 维向量）
        vectorStore.add(chunkedDocuments);
        System.out.println("返回切片的数量 = " + chunkedDocuments);
        // 返回切片的数量
        return chunkedDocuments.size();
    }
    /**
     * RAG 问答核心逻辑
     */
    /*
    * VectorStore 还能帮你过滤
你刚才不是问怎么自定义插入（比如加上 userId）吗？
如果你用了 TokenTextSplitter 切片后，把 userId 塞进了 Document 的元数据里，那么在检索时，VectorStore 也能帮你先过滤，再比对：

java
SearchRequest request = SearchRequest.builder()
        .query(question)
        .topK(3)
        // 👇 核心魔法：在数据库里执行 SQL 时，会自动加上 WHERE metadata->>'userId' = '1'
        .filterExpression("userId == 1")
        .build();

// 这样搜出来的，就只有 userId=1 的私有文档，绝对不会串台
List<Document> docs = vectorStore.similaritySearch(request);
    * */
    public String askQuestion(String question){
        // 1. 构造搜索请求：去向量库查最相近的 3 条数据，相似度必须大于 0.5
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(3)
                .similarityThreshold(0.5)
                .build();
        // 2. 执行向量检索（这里会自动把问题变成向量去匹配）
        List<Document> similarDocuments = vectorStore.similaritySearch(searchRequest);
        // 3. 如果没搜到，直接拒绝回答，防止 AI 瞎编
        if(similarDocuments.isEmpty()){
            return "抱歉，在您的知识库中没有找到相关资料，我无法回答这个问题。";
        }
        // 4. 把搜到的文本片段拼接成参考资料
        StringBuilder context  = new StringBuilder();

        for (Document doc : similarDocuments) {
            context.append(doc.getText()).append("\n");
        }
        // 5. 构建提示词，强制大模型基于资料回答
        String prompt = """
                你是一个严谨的知识库助手。请**完全根据**下面提供的【参考资料】来回答用户的问题。
                如果参考资料中没有答案，请直接回答“我不知道”，绝对不要编造内容。
                
                【参考资料】：
                %s
                
                【用户问题】：
                %s
                """.formatted(context.toString(), question);

        // 6. 调用大模型
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }
}