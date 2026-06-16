# Research: RAG Document Management

## Decision: Extend Existing RAG Document Model In Place

Extend `knowledge_document` with title, category, tags, status, failure message,
updated/indexed timestamps, and extracted text needed for reprocessing. Keep chunks in
`knowledge_chunk`.

**Rationale**: The project already has a simple document/chunk model. Extending it keeps
foreign keys, deletion behavior, and source attribution straightforward while avoiding a
second metadata table for v1.

**Alternatives considered**:

- Separate `knowledge_document_metadata` table: rejected because the metadata is
  one-to-one with the document and would add joins without clear benefit.
- Store all metadata as JSON only: rejected because source/tags/category need reliable
  filtering.

## Decision: Store Tags as Normalized Text Array

Store document tags as normalized lowercase `text[]` values. Trim whitespace, remove
empty values, and de-duplicate case-insensitively on upload or metadata update.

**Rationale**: Tags are simple multi-value labels. A native text array is easy to query
with overlap/containment operators and avoids ad hoc string parsing.

**Alternatives considered**:

- JSONB tags: flexible but unnecessary for simple labels.
- Comma-separated string: rejected because filtering and normalization become fragile.

## Decision: Add Category as a First-Class Metadata Field

Treat category as optional single-value metadata alongside title, source, and tags.
Retrieval filters support source and tags in v1; category is returned and editable but
is not required as a chat filter unless added by a later task.

**Rationale**: The user explicitly asked to update category as metadata, while examples
for chat filtering mention source and tags. This keeps scope aligned without preventing
future category filtering.

**Alternatives considered**:

- Implement category filtering immediately: deferred to avoid broadening the stated chat
  filter requirement beyond source/tags.
- Model category as a tag: rejected because category and tags have different user intent.

## Decision: Use Synchronous Reindexing for v1

`POST /api/v1/rag/documents/{id}/reindex` reprocesses the selected document in the
request/response cycle. It marks status as `PROCESSING`, replaces chunks on success, and
sets `FAILED` with a safe failure message on failure.

**Rationale**: The spec assumes synchronous v1 behavior and the current project has no
queue/background worker infrastructure. Synchronous reindexing keeps operational behavior
observable and testable.

**Alternatives considered**:

- Asynchronous job queue: rejected for v1 because it requires new infrastructure.
- Delete/reupload workflow only: rejected because the feature explicitly asks for
  reprocessing without forcing deletion.

## Decision: Persist Extracted Text to Support Reindexing

Store the extracted text associated with an uploaded document so reindexing can rebuild
chunks and embeddings without requiring the original file upload.

**Rationale**: Current ingestion stores chunks but not full extracted text. Reindexing
after chunking or embedding changes needs a stable source representation.

**Alternatives considered**:

- Require file upload for every reindex: rejected because the feature says reprocess a
  document, not upload a replacement.
- Reconstruct extracted text by concatenating chunks: rejected because chunking loses
  original boundaries and may duplicate overlap.

## Decision: Filter Retrieval in Vector Search

Add filters to `RagOptionsRequest` and `RagQueryOptions`, and apply source/tag/status
constraints inside `PgVectorStore.searchSimilar` before returning chunks.

**Rationale**: Filtering must prevent non-matching chunks from influencing model input or
appearing as sources. Applying filters in the vector query keeps behavior deterministic.

**Alternatives considered**:

- Retrieve first, then filter in service: rejected because top-K could be exhausted by
  non-matching chunks and produce lower-quality results.
- Filter sources only in the response: rejected because non-matching chunks would still
  influence the answer.

## Decision: Keep Existing Endpoint Compatibility

Existing upload/list/delete endpoints and chat requests remain valid. New fields are
optional in requests and additive in responses.

**Rationale**: The project README and tests already document existing API flows. This
feature should enrich RAG management without breaking current consumers.

**Alternatives considered**:

- Replace existing document endpoints with a new API shape: rejected due to avoidable
  compatibility risk.

## Decision: Continue MockMvc and Service-Level Tests

Use MockMvc/WebMvcTest for REST contract behavior and focused service/store tests for
status transitions, reindexing, and filtered retrieval. Spring Boot documentation supports
MockMvc-based MVC endpoint tests and transaction-managed service/JDBC testing.

**Rationale**: This matches the current project test style and avoids introducing new
test infrastructure.

**Alternatives considered**:

- Full server tests for all cases: useful for smoke validation but too slow as the main
  coverage mechanism.
