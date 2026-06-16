---
description: "Task list for RAG document management implementation"
---

# Tasks: RAG Document Management

**Input**: Design documents from `/specs/002-rag-document-management/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/rag-document-management.openapi.yaml, quickstart.md

**Tests**: Required for this feature because it changes public REST contracts, document persistence, RAG retrieval behavior, status transitions, and backward compatibility.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: Which user story this task belongs to (US1, US2, US3, US4)
- Include exact file paths in descriptions

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Add shared schema, data types, request/response DTOs, and metadata normalization used by all stories.

- [ ] T001 Extend `knowledge_document` schema with title/category/tags/status/failure/extracted text/timestamps and indexes in `src/main/resources/schema.sql`
- [ ] T002 [P] Add document status enum `StoredDocumentStatus` in `src/main/java/com/example/generativechat/rag/StoredDocumentStatus.java`
- [ ] T003 [P] Extend `StoredDocument` with title/category/tags/status/failure/updated/indexed fields in `src/main/java/com/example/generativechat/rag/StoredDocument.java`
- [ ] T004 [P] Add indexed chunk record `StoredDocumentChunk` in `src/main/java/com/example/generativechat/rag/StoredDocumentChunk.java`
- [ ] T005 [P] Add retrieval filter record `RagRetrievalFilter` in `src/main/java/com/example/generativechat/rag/RagRetrievalFilter.java`
- [ ] T006 [P] Add metadata update DTO `RagDocumentMetadataUpdateRequest` in `src/main/java/com/example/generativechat/dto/RagDocumentMetadataUpdateRequest.java`
- [ ] T007 [P] Add chunks response DTOs `RagDocumentChunksResponse` and `RagDocumentChunkResponse` in `src/main/java/com/example/generativechat/dto/RagDocumentChunksResponse.java`
- [ ] T008 [P] Add chunk item DTO `RagDocumentChunkResponse` in `src/main/java/com/example/generativechat/dto/RagDocumentChunkResponse.java`
- [ ] T009 [P] Add reindex response DTO `RagDocumentReindexResponse` in `src/main/java/com/example/generativechat/dto/RagDocumentReindexResponse.java`
- [ ] T010 [P] Extend `RagDocumentResponse` with metadata/status fields in `src/main/java/com/example/generativechat/dto/RagDocumentResponse.java`
- [ ] T011 [P] Add tag normalization helper `RagMetadataNormalizer` in `src/main/java/com/example/generativechat/rag/RagMetadataNormalizer.java`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Update service/store contracts and shared mappings before user-story behavior is implemented.

**CRITICAL**: No user story work can begin until this phase is complete.

- [ ] T012 Extend `RagOptionsRequest` with optional source and tags filters in `src/main/java/com/example/generativechat/dto/RagOptionsRequest.java`
- [ ] T013 Extend `RagQueryOptions` with `RagRetrievalFilter` in `src/main/java/com/example/generativechat/rag/RagQueryOptions.java`
- [ ] T014 Update `DefaultChatService.toRagQueryOptions` to pass source/tags filters in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [ ] T015 Extend `RagService` with get/update/chunks/reindex method signatures in `src/main/java/com/example/generativechat/rag/RagService.java`
- [ ] T016 Update `RagController.toResponse` mapping for enriched document metadata in `src/main/java/com/example/generativechat/controller/RagController.java`
- [ ] T017 Update `PgVectorStore.DOCUMENT_ROW_MAPPER` to map enriched document fields in `src/main/java/com/example/generativechat/rag/PgVectorStore.java`
- [ ] T018 Update upload ingestion to store extracted text and normalized metadata defaults in `src/main/java/com/example/generativechat/rag/DefaultRagService.java`
- [ ] T019 Add shared service tests for metadata normalization in `src/test/java/com/example/generativechat/rag/RagMetadataNormalizerTest.java`
- [ ] T020 Add backward-compatible document listing controller test in `src/test/java/com/example/generativechat/controller/RagControllerTest.java`

**Checkpoint**: Shared DTOs, schema, and service/store contracts are ready.

---

## Phase 3: User Story 1 - Filter RAG Answers by Document Metadata (Priority: P1)

**Goal**: Chat requests with RAG enabled can constrain retrieval by source and/or tags, and returned sources only come from matching indexed documents.

**Independent Test**: Prepare indexed documents with different source/tag metadata, ask the same chat question with filters, and verify only matching sources are eligible and returned.

### Tests for User Story 1

- [ ] T021 [P] [US1] Add service test for source filter propagation from chat request in `src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java`
- [ ] T022 [P] [US1] Add RAG service test for tag filter propagation to store search in `src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java`
- [ ] T023 [P] [US1] Add vector store test for source-filtered retrieval excluding other sources in `src/test/java/com/example/generativechat/rag/PgVectorStoreTest.java`
- [ ] T024 [P] [US1] Add vector store test for tag-filtered retrieval and combined source+tag filtering in `src/test/java/com/example/generativechat/rag/PgVectorStoreTest.java`
- [ ] T025 [P] [US1] Add controller contract test for `rag.source` and `rag.tags` request fields in `src/test/java/com/example/generativechat/controller/ChatControllerTest.java`

### Implementation for User Story 1

- [ ] T026 [US1] Update `DefaultRagService.retrieve` to pass retrieval filters into vector search in `src/main/java/com/example/generativechat/rag/DefaultRagService.java`
- [ ] T027 [US1] Update `PgVectorStore.searchSimilar` signature to accept `RagRetrievalFilter` in `src/main/java/com/example/generativechat/rag/PgVectorStore.java`
- [ ] T028 [US1] Apply `status = INDEXED`, source, and tag constraints inside vector search SQL in `src/main/java/com/example/generativechat/rag/PgVectorStore.java`
- [ ] T029 [US1] Ensure empty filter matches preserve current unfiltered retrieval behavior in `src/main/java/com/example/generativechat/rag/PgVectorStore.java`
- [ ] T030 [US1] Ensure returned `RagSourceResponse` values remain tied to matching chunks in `src/main/java/com/example/generativechat/service/DefaultChatService.java`

**Checkpoint**: Filtered and unfiltered RAG chat behavior is independently testable.

---

## Phase 4: User Story 2 - Manage Document Metadata (Priority: P2)

**Goal**: API consumers can edit title, source, category, and tags for an existing RAG document and see updated metadata in reads and filters.

**Independent Test**: Update metadata for one document, retrieve it and the document list, then use the updated source/tags in filtered chat.

### Tests for User Story 2

- [ ] T031 [P] [US2] Add controller contract test for `PATCH /api/v1/rag/documents/{id}` success in `src/test/java/com/example/generativechat/controller/RagControllerTest.java`
- [ ] T032 [P] [US2] Add controller contract test for metadata update validation failure in `src/test/java/com/example/generativechat/controller/RagControllerTest.java`
- [ ] T033 [P] [US2] Add controller contract test for unknown document metadata update returning 404 in `src/test/java/com/example/generativechat/controller/RagControllerTest.java`
- [ ] T034 [P] [US2] Add service test for trimming/lowercasing/deduplicating metadata tags in `src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java`
- [ ] T035 [P] [US2] Add store test for persisted metadata update and retrieval in `src/test/java/com/example/generativechat/rag/PgVectorStoreTest.java`

### Implementation for User Story 2

- [ ] T036 [US2] Add `PATCH /api/v1/rag/documents/{id}` endpoint to `src/main/java/com/example/generativechat/controller/RagController.java`
- [ ] T037 [US2] Add `GET /api/v1/rag/documents/{id}` endpoint to `src/main/java/com/example/generativechat/controller/RagController.java`
- [ ] T038 [US2] Implement metadata update orchestration in `src/main/java/com/example/generativechat/rag/DefaultRagService.java`
- [ ] T039 [US2] Implement `findDocumentById` and `updateDocumentMetadata` in `src/main/java/com/example/generativechat/rag/PgVectorStore.java`
- [ ] T040 [US2] Normalize source/category/title/tags before persistence in `src/main/java/com/example/generativechat/rag/RagMetadataNormalizer.java`
- [ ] T041 [US2] Update upload endpoint to accept title/category/tags request params in `src/main/java/com/example/generativechat/controller/RagController.java`
- [ ] T042 [US2] Update upload service signature and calls to persist title/category/tags in `src/main/java/com/example/generativechat/rag/RagService.java`

**Checkpoint**: Metadata management works and remains compatible with current upload/list flows.

---

## Phase 5: User Story 3 - Inspect Indexed Chunks (Priority: P3)

**Goal**: API consumers can retrieve ordered, safe chunk previews for a selected document.

**Independent Test**: Request chunks for an indexed document and verify ordered chunk indexes, document metadata, safe previews, empty result behavior, and not-found behavior.

### Tests for User Story 3

- [ ] T043 [P] [US3] Add controller contract test for `GET /api/v1/rag/documents/{id}/chunks` ordered response in `src/test/java/com/example/generativechat/controller/RagControllerTest.java`
- [ ] T044 [P] [US3] Add controller contract test for unknown document chunks returning 404 in `src/test/java/com/example/generativechat/controller/RagControllerTest.java`
- [ ] T045 [P] [US3] Add service test for chunk preview length and ordering in `src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java`
- [ ] T046 [P] [US3] Add store test for listing chunks by document order in `src/test/java/com/example/generativechat/rag/PgVectorStoreTest.java`

### Implementation for User Story 3

- [ ] T047 [US3] Add `GET /api/v1/rag/documents/{id}/chunks` endpoint to `src/main/java/com/example/generativechat/controller/RagController.java`
- [ ] T048 [US3] Implement chunk inspection service method in `src/main/java/com/example/generativechat/rag/DefaultRagService.java`
- [ ] T049 [US3] Implement `listChunksForDocument` in `src/main/java/com/example/generativechat/rag/PgVectorStore.java`
- [ ] T050 [US3] Map chunks to safe preview DTOs in `src/main/java/com/example/generativechat/controller/RagController.java`
- [ ] T051 [US3] Ensure chunk inspection verifies document existence before returning chunks in `src/main/java/com/example/generativechat/rag/DefaultRagService.java`

**Checkpoint**: Chunk audit behavior works without exposing embeddings or unsafe internals.

---

## Phase 6: User Story 4 - Track and Reprocess Document Indexing (Priority: P4)

**Goal**: API consumers can see document indexing status and synchronously reprocess one document, with success/failure reflected safely.

**Independent Test**: Reindex a document, verify status transitions and refreshed chunks on success, and verify failed reindex returns FAILED with a safe message.

### Tests for User Story 4

- [ ] T052 [P] [US4] Add controller contract test for `POST /api/v1/rag/documents/{id}/reindex` success in `src/test/java/com/example/generativechat/controller/RagControllerTest.java`
- [ ] T053 [P] [US4] Add controller contract test for reindex unknown document returning 404 in `src/test/java/com/example/generativechat/controller/RagControllerTest.java`
- [ ] T054 [P] [US4] Add service test for successful reindex replacing chunks and setting INDEXED in `src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java`
- [ ] T055 [P] [US4] Add service test for failed reindex setting FAILED and safe failure message in `src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java`
- [ ] T056 [P] [US4] Add store test for status transition updates in `src/test/java/com/example/generativechat/rag/PgVectorStoreTest.java`

### Implementation for User Story 4

- [ ] T057 [US4] Add `POST /api/v1/rag/documents/{id}/reindex` endpoint to `src/main/java/com/example/generativechat/controller/RagController.java`
- [ ] T058 [US4] Implement synchronous reindex orchestration in `src/main/java/com/example/generativechat/rag/DefaultRagService.java`
- [ ] T059 [US4] Implement store methods to mark PROCESSING/INDEXED/FAILED in `src/main/java/com/example/generativechat/rag/PgVectorStore.java`
- [ ] T060 [US4] Implement chunk replacement for reindex success in `src/main/java/com/example/generativechat/rag/PgVectorStore.java`
- [ ] T061 [US4] Store and reuse extracted text for upload and reindex in `src/main/java/com/example/generativechat/rag/DefaultRagService.java`
- [ ] T062 [US4] Add safe failure message sanitization for ingestion and reindex failures in `src/main/java/com/example/generativechat/rag/DefaultRagService.java`
- [ ] T063 [US4] Return `RagDocumentReindexResponse` from reindex endpoint in `src/main/java/com/example/generativechat/controller/RagController.java`

**Checkpoint**: Status and reindex behavior are visible, recoverable, and safe.

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Align docs/contracts and validate end-to-end behavior.

- [ ] T064 [P] Update RAG document management examples in `README.md`
- [ ] T065 [P] Align quickstart examples with final field names in `specs/002-rag-document-management/quickstart.md`
- [ ] T066 [P] Verify OpenAPI contract matches final DTO fields in `specs/002-rag-document-management/contracts/rag-document-management.openapi.yaml`
- [ ] T067 Add safe logs for ingestion, metadata update, filtered retrieval, and reindex outcomes in `src/main/java/com/example/generativechat/rag/DefaultRagService.java`
- [ ] T068 Run controller/service/store tests defined by `build.gradle` with `./gradlew test` or Docker build fallback
- [ ] T069 Run Docker Compose quickstart validation from `specs/002-rag-document-management/quickstart.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies.
- **Foundational (Phase 2)**: Depends on Phase 1; blocks all user stories.
- **US1 Filter RAG Answers (Phase 3)**: Depends on Phase 2; MVP scope.
- **US2 Manage Metadata (Phase 4)**: Depends on Phase 2; can run after US1 foundation, but final filter validation benefits from US1.
- **US3 Inspect Chunks (Phase 5)**: Depends on Phase 2 and can run independently after store methods exist.
- **US4 Track/Reprocess (Phase 6)**: Depends on Phase 2 and chunk replacement behavior; best after US3 store chunk reads are stable.
- **Polish (Phase 7)**: Depends on desired user stories being complete.

### User Story Dependencies

- **US1**: Requires metadata fields and filter options; independent from metadata update endpoints if test data is seeded.
- **US2**: Requires metadata schema and normalizer; enables real user-driven filter maintenance.
- **US3**: Requires document/chunk lookup; independent from chat filtering.
- **US4**: Requires extracted text, status fields, and chunk replacement; depends on shared ingestion/chunking pipeline.

### Within Each User Story

- Write contract/service/store tests before implementation tasks.
- DTO and schema changes precede controller/service changes.
- Store methods precede service orchestration, and service orchestration precedes controller endpoint mapping.
- Documentation and OpenAPI verification happen after final field names stabilize.

---

## Parallel Opportunities

- T002-T011 can run in parallel after T001 is understood because they create separate files or DTOs.
- T019-T020 can run while foundational mapping changes are being implemented.
- US1 tests T021-T025 can run in parallel before US1 implementation.
- US2 tests T031-T035 can run in parallel before US2 implementation.
- US3 tests T043-T046 can run in parallel before US3 implementation.
- US4 tests T052-T056 can run in parallel before US4 implementation.
- Polish docs T064-T066 can run in parallel after DTO fields stabilize.

## Parallel Example: User Story 1

```bash
Task: "Add service test for source filter propagation from chat request in src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java"
Task: "Add RAG service test for tag filter propagation to store search in src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java"
Task: "Add vector store test for source-filtered retrieval excluding other sources in src/test/java/com/example/generativechat/rag/PgVectorStoreTest.java"
```

## Parallel Example: User Story 2

```bash
Task: "Add controller contract test for PATCH /api/v1/rag/documents/{id} success in src/test/java/com/example/generativechat/controller/RagControllerTest.java"
Task: "Add service test for trimming/lowercasing/deduplicating metadata tags in src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java"
Task: "Add store test for persisted metadata update and retrieval in src/test/java/com/example/generativechat/rag/PgVectorStoreTest.java"
```

## Parallel Example: User Story 3

```bash
Task: "Add controller contract test for GET /api/v1/rag/documents/{id}/chunks ordered response in src/test/java/com/example/generativechat/controller/RagControllerTest.java"
Task: "Add service test for chunk preview length and ordering in src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java"
Task: "Add store test for listing chunks by document order in src/test/java/com/example/generativechat/rag/PgVectorStoreTest.java"
```

## Parallel Example: User Story 4

```bash
Task: "Add controller contract test for POST /api/v1/rag/documents/{id}/reindex success in src/test/java/com/example/generativechat/controller/RagControllerTest.java"
Task: "Add service test for successful reindex replacing chunks and setting INDEXED in src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java"
Task: "Add service test for failed reindex setting FAILED and safe failure message in src/test/java/com/example/generativechat/rag/DefaultRagServiceTest.java"
```

---

## Implementation Strategy

### MVP First (US1 Only)

1. Complete Phase 1 and Phase 2.
2. Implement Phase 3 so chat RAG can filter by source and tags while preserving unfiltered behavior.
3. Validate returned sources never include documents outside the filters.

### Incremental Delivery

1. Add shared schema, metadata model, and filter plumbing.
2. Deliver US1 filtered retrieval.
3. Deliver US2 metadata management.
4. Deliver US3 chunk inspection.
5. Deliver US4 status/reindex.
6. Validate docs, OpenAPI, tests, and Docker quickstart.

### Notes

- Preserve compatibility for existing upload/list/delete and chat requests.
- Treat tags case-insensitively and store them normalized.
- Do not expose embeddings through chunk inspection.
- Keep failed or processing documents out of retrieval unless they have successfully indexed chunks and `INDEXED` status.
