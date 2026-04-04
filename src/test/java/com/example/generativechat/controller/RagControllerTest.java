package com.example.generativechat.controller;

import com.example.generativechat.rag.RagService;
import com.example.generativechat.rag.StoredDocument;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.TEXT_PLAIN_VALUE;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RagController.class)
class RagControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RagService ragService;

    @Test
    void shouldUploadDocument() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "knowledge.txt",
                TEXT_PLAIN_VALUE,
                "LangChain4j supports retrieval".getBytes()
        );

        when(ragService.ingest(any(), eq("docs"))).thenReturn(
                new StoredDocument(1L, "knowledge.txt", TEXT_PLAIN_VALUE, "docs", 2, Instant.parse("2026-04-04T12:00:00Z"))
        );

        mockMvc.perform(multipart("/api/v1/rag/documents")
                        .file(file)
                        .param("source", "docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.filename").value("knowledge.txt"))
                .andExpect(jsonPath("$.chunkCount").value(2));
    }

    @Test
    void shouldListDocuments() throws Exception {
        when(ragService.listDocuments()).thenReturn(List.of(
                new StoredDocument(1L, "knowledge.txt", TEXT_PLAIN_VALUE, "upload", 2, Instant.parse("2026-04-04T12:00:00Z"))
        ));

        mockMvc.perform(get("/api/v1/rag/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].filename").value("knowledge.txt"));
    }

    @Test
    void shouldDeleteDocument() throws Exception {
        doNothing().when(ragService).deleteDocument(1L);

        mockMvc.perform(delete("/api/v1/rag/documents/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELETED"));
    }

    @Test
    void shouldExposeRagHealth() throws Exception {
        when(ragService.isDatabaseReady()).thenReturn(true);
        when(ragService.isVectorExtensionReady()).thenReturn(true);

        mockMvc.perform(get("/api/v1/rag/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.vectorExtensionReady").value(true));
    }
}
