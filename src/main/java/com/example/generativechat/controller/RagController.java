package com.example.generativechat.controller;

import com.example.generativechat.dto.RagDeleteDocumentResponse;
import com.example.generativechat.dto.RagDocumentResponse;
import com.example.generativechat.dto.RagHealthResponse;
import com.example.generativechat.rag.RagService;
import com.example.generativechat.rag.StoredDocument;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping("/documents")
    public ResponseEntity<RagDocumentResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "source", required = false) String source
    ) {
        StoredDocument document = ragService.ingest(file, source);
        return ResponseEntity.ok(toResponse(document));
    }

    @GetMapping("/documents")
    public ResponseEntity<List<RagDocumentResponse>> list() {
        return ResponseEntity.ok(ragService.listDocuments().stream().map(this::toResponse).toList());
    }

    @DeleteMapping("/documents/{id}")
    public ResponseEntity<RagDeleteDocumentResponse> delete(@PathVariable Long id) {
        ragService.deleteDocument(id);
        return ResponseEntity.ok(new RagDeleteDocumentResponse(id, "DELETED"));
    }

    @GetMapping("/health")
    public ResponseEntity<RagHealthResponse> health() {
        boolean databaseReady = ragService.isDatabaseReady();
        boolean vectorReady = ragService.isVectorExtensionReady();
        return ResponseEntity.ok(new RagHealthResponse(
                databaseReady && vectorReady ? "UP" : "DEGRADED",
                databaseReady,
                vectorReady
        ));
    }

    private RagDocumentResponse toResponse(StoredDocument document) {
        return new RagDocumentResponse(
                document.id(),
                document.filename(),
                document.contentType(),
                StringUtils.hasText(document.source()) ? document.source() : "upload",
                document.chunkCount(),
                document.createdAt()
        );
    }
}
