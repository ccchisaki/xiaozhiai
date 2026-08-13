package com.atguigu.xiaozhi.config;

import com.atguigu.xiaozhi.service.KnowledgeIngestionService;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RagConfig {

    @Bean
    @ConditionalOnProperty(name = "xiaozhi.rag.store", havingValue = "memory", matchIfMissing = true)
    EmbeddingStore<TextSegment> inMemoryEmbeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    @Bean
    @ConditionalOnProperty(name = "xiaozhi.rag.store", havingValue = "pinecone")
    EmbeddingStore<TextSegment> pineconeEmbeddingStore(
            @Value("${xiaozhi.rag.pinecone.api-key}") String apiKey,
            @Value("${xiaozhi.rag.pinecone.index}") String index,
            @Value("${xiaozhi.rag.pinecone.namespace:xiaozhi}") String namespace) {
        return PineconeEmbeddingStore.builder()
                .apiKey(apiKey)
                .index(index)
                .nameSpace(namespace)
                .build();
    }

    @Bean
    ContentRetriever contentRetrieverXiaozhi(
            EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingModel embeddingModelXiaozhi,
            KnowledgeIngestionService ingestionService,
            @Value("${xiaozhi.rag.store:memory}") String storeType) {
        if ("memory".equalsIgnoreCase(storeType)) {
            ingestionService.ingestClasspathKnowledge(embeddingStore, embeddingModelXiaozhi);
        }
        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModelXiaozhi)
                .maxResults(1)
                .minScore(0.80)
                .build();
    }
}
