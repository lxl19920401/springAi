package com.example.springai.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
public class PgVectorStoreConfig {

    @Bean
    public VectorStore vectorStore(@Qualifier("ollamaEmbeddingModel") EmbeddingModel embeddingModel) {
        // 👇 直接在这里手动 new 一个连 PostgreSQL 的数据源，彻底避免和 MySQL 冲突
        DriverManagerDataSource pgDataSource = new DriverManagerDataSource();
        pgDataSource.setDriverClassName("org.postgresql.Driver");
        pgDataSource.setUrl("jdbc:postgresql://localhost:5432/ai_knowledge");
        pgDataSource.setUsername("postgres");
        pgDataSource.setPassword("postgres");

        JdbcTemplate pgJdbcTemplate = new JdbcTemplate(pgDataSource);

        return PgVectorStore.builder(pgJdbcTemplate, embeddingModel)
                .dimensions(1024)
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(false)
                .vectorTableName("test_document") // 👈 核心修复：强制指定你的表名！
                .build();
    }
}