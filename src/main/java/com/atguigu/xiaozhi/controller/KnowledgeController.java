package com.atguigu.xiaozhi.controller;

import com.atguigu.xiaozhi.service.KnowledgeIngestionService;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/xiaozhi/knowledge")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "xiaozhi.rag.store", havingValue = "pinecone")
public class KnowledgeController {

    private final KnowledgeIngestionService ingestionService;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final EmbeddingModel embeddingModelXiaozhi;

    @PostMapping("/reindex")
    public Map<String, Object> reindex() {
        int documentCount = ingestionService.ingestClasspathKnowledge(embeddingStore, embeddingModelXiaozhi);
        return Map.of("success", true, "documentCount", documentCount);
    }
}
