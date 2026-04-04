package com.example.generativechat.rag;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface RagService {

    StoredDocument ingest(MultipartFile file, String source);

    List<StoredDocument> listDocuments();

    void deleteDocument(Long id);

    RagContext retrieve(String query, RagQueryOptions options);

    boolean isDatabaseReady();

    boolean isVectorExtensionReady();
}
