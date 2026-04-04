package com.example.generativechat.rag;

import com.example.generativechat.config.AiProperties;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DefaultRagService implements RagService {

    private final DocumentTextExtractor documentTextExtractor;
    private final TextChunker textChunker;
    private final EmbeddingClient embeddingClient;
    private final PgVectorStore pgVectorStore;
    private final AiProperties aiProperties;

    public DefaultRagService(
            DocumentTextExtractor documentTextExtractor,
            TextChunker textChunker,
            EmbeddingClient embeddingClient,
            PgVectorStore pgVectorStore,
            AiProperties aiProperties
    ) {
        this.documentTextExtractor = documentTextExtractor;
        this.textChunker = textChunker;
        this.embeddingClient = embeddingClient;
        this.pgVectorStore = pgVectorStore;
        this.aiProperties = aiProperties;
    }

    @Override
    @Transactional
    public StoredDocument ingest(MultipartFile file, String source) {
        String text = documentTextExtractor.extract(file);
        List<String> chunks = textChunker.chunk(text);
        List<List<Float>> embeddings = chunks.stream()
                .map(embeddingClient::embed)
                .toList();

        return pgVectorStore.saveDocument(
                file.getOriginalFilename(),
                StringUtils.hasText(file.getContentType()) ? file.getContentType() : "text/plain",
                StringUtils.hasText(source) ? source.trim() : "upload",
                chunks,
                embeddings
        );
    }

    @Override
    public List<StoredDocument> listDocuments() {
        return pgVectorStore.listDocuments();
    }

    @Override
    public void deleteDocument(Long id) {
        pgVectorStore.deleteDocument(id);
    }

    @Override
    public RagContext retrieve(String query, RagQueryOptions options) {
        if (!aiProperties.getRag().isEnabled() || !options.enabled() || !StringUtils.hasText(query)) {
            return RagContext.disabled();
        }

        List<Float> embedding = embeddingClient.embed(query);
        List<RagChunk> chunks = pgVectorStore.searchSimilar(
                embedding,
                options.topK(),
                aiProperties.getRag().getMinScore()
        );
        return new RagContext(true, chunks);
    }

    @Override
    public boolean isDatabaseReady() {
        return pgVectorStore.isDatabaseReady();
    }

    @Override
    public boolean isVectorExtensionReady() {
        return pgVectorStore.isVectorExtensionReady();
    }
}
