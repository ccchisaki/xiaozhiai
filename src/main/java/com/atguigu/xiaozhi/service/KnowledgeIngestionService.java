package com.atguigu.xiaozhi.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Service
public class KnowledgeIngestionService {

    public int ingestClasspathKnowledge(EmbeddingStore<TextSegment> embeddingStore,
                                        EmbeddingModel embeddingModel) {
        List<Document> documents = loadDocuments();
        EmbeddingStoreIngestor.builder()
                .embeddingStore(embeddingStore)
                .embeddingModel(embeddingModel)
                .build()
                .ingest(documents);
        return documents.size();
    }

    private List<Document> loadDocuments() {
        try {
            Resource[] resources = new PathMatchingResourcePatternResolver()
                    .getResources("classpath*:knowledge/*.md");
            if (resources.length == 0) {
                throw new IllegalStateException("classpath:knowledge 目录中没有 Markdown 知识库文件");
            }
            List<Document> documents = new ArrayList<>();
            for (Resource resource : resources) {
                Path path;
                if (resource.isFile()) {
                    path = resource.getFile().toPath();
                } else {
                    path = Files.createTempFile("xiaozhi-knowledge-", ".md");
                    try (var input = resource.getInputStream()) {
                        Files.copy(input, path, StandardCopyOption.REPLACE_EXISTING);
                    }
                    path.toFile().deleteOnExit();
                }
                documents.add(FileSystemDocumentLoader.loadDocument(path));
            }
            return documents;
        } catch (IOException exception) {
            throw new IllegalStateException("读取知识库失败", exception);
        }
    }
}
