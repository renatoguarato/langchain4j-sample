# Implementation Plan: RAG Document Management

**Branch**: `003-rag-document-management` | **Date**: 2026-05-19 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/002-rag-document-management/spec.md`

## Summary

Extend the existing RAG document API so clients can manage document metadata, inspect
indexed chunks, see ingestion/reindex status, reprocess documents, and constrain chat
retrieval by `source` and `tags`. The implementation keeps the current upload/list/delete
and chat flows compatible while enriching document records and RAG options.

The technical approach keeps the existing Spring MVC controller/service/store structure:
`RagController` exposes management endpoints, `DefaultRagService` coordinates extraction,
chunking, embedding, status transitions, and reindexing, `PgVectorStore` owns PostgreSQL
and pgvector access, and `DefaultChatService` continues to call RAG through `RagService`
using expanded retrieval options.

## Technical Context

**Language/Version**: Java 21  
**Primary Dependencies**: Spring Boot 3.5.3, Spring MVC, Spring Validation, Spring JDBC,
Spring transactions, LangChain4j 1.11.0, PostgreSQL JDBC, pgvector, existing Ollama
embedding client and OpenAI-compatible chat gateway  
**Storage**: Existing PostgreSQL schema extended from `knowledge_document` and
`knowledge_chunk`; no new storage technology  
**Testing**: JUnit 5, Spring Boot Test, MockMvc/WebMvcTest for REST contracts, Mockito
service tests, JDBC-focused store tests where persistence behavior is touched  
**Target Platform**: Docker Compose local stack and Linux-compatible container runtime  
**Project Type**: Single Spring Boot REST API  
**Performance Goals**: Retrieve up to 500 chunks for one document in order; filtered
retrieval must apply metadata constraints before returning RAG sources; reindexing is
synchronous for v1  
**Constraints**: Preserve current document upload/list/delete and unfiltered chat
behavior; do not expose secrets, prompts, provider credentials, or full private document
contents through status or chunk audit responses; keep source attribution tied to returned
chunks  
**Scale/Scope**: Document metadata updates, chunk inspection, document status, synchronous
reindexing, filtered retrieval by source/tags/category, and response source clarity

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Clarity and Small Units**: PASS. Controller, service, store, DTO, and RAG retrieval
  boundaries remain explicit. New metadata/status/reindex behavior is owned by RAG
  components, not chat model integration code.
- **Explicit Boundaries**: PASS. File extraction, chunking, embeddings, pgvector search,
  and chat generation remain behind existing service/store interfaces. Filter criteria
  enter chat only through RAG options.
- **Testable Behavior**: PASS. Plan includes contract tests for management endpoints,
  service tests for status/reindex transitions, and retrieval tests for source/tag/category
  filtering and unfiltered compatibility.
- **Observable Failures**: PASS. Ingestion/reindex failures are represented through safe
  document status and failure message fields while preserving existing error responses.
- **Configuration and Data Integrity**: PASS. Plan records status transitions, source/tag
  normalization, indexed chunk replacement, and filter consistency from ingestion through
  chat source attribution.

Post-design re-check: PASS. `research.md`, `data-model.md`,
`contracts/rag-document-management.openapi.yaml`, and `quickstart.md` keep these
boundaries and add no constitution violations.

## Project Structure

### Documentation (this feature)

```text
specs/002-rag-document-management/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── rag-document-management.openapi.yaml
└── checklists/
    └── requirements.md
```

### Source Code (repository root)

```text
src/main/java/com/example/generativechat/
├── controller/
│   ├── ChatController.java
│   └── RagController.java
├── dto/
│   ├── ChatCompletionRequest.java
│   ├── RagDocumentMetadataUpdateRequest.java
│   ├── RagDocumentResponse.java
│   ├── RagDocumentChunksResponse.java
│   ├── RagDocumentChunkResponse.java
│   ├── RagDocumentReindexResponse.java
│   ├── RagOptionsRequest.java
│   └── RagSourceResponse.java
├── exception/
│   └── GlobalExceptionHandler.java
├── rag/
│   ├── DefaultRagService.java
│   ├── PgVectorStore.java
│   ├── RagQueryOptions.java
│   ├── RagRetrievalFilter.java
│   ├── StoredDocument.java
│   ├── StoredDocumentChunk.java
│   └── StoredDocumentStatus.java
└── service/
    └── DefaultChatService.java

src/main/resources/
└── schema.sql

src/test/java/com/example/generativechat/
├── controller/
│   ├── ChatControllerTest.java
│   └── RagControllerTest.java
├── rag/
│   ├── DefaultRagServiceTest.java
│   └── PgVectorStoreTest.java
└── service/
    └── DefaultChatServiceTest.java
```

**Structure Decision**: Keep a single Spring Boot project and extend the existing RAG
package rather than adding a separate document-management module. The feature is tightly
coupled to ingestion, vector search, and source attribution, so the existing RAG boundary
is the correct owner.

## Complexity Tracking

No constitution violations.
