# Feature Specification: RAG Document Management

**Feature Branch**: `003-rag-document-management`  
**Created**: 2026-05-19  
**Status**: Draft  
**Input**: User description: "Adicionar gestao avancada de documentos RAG, permitindo editar metadados, consultar chunks indexados, acompanhar status de ingestao, reprocessar documentos e filtrar a recuperacao por source ou tags durante o chat."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Filter RAG Answers by Document Metadata (Priority: P1)

As an API consumer, I want to limit document-grounded answers to selected document
sources or tags so the assistant answers using the intended subset of the knowledge
base.

**Why this priority**: Filtering retrieval directly affects answer correctness and is
the highest-value behavior for consumers using multiple document groups.

**Independent Test**: Upload or prepare documents with different sources and tags,
ask the same grounded question with a filter, and verify that only matching documents
can influence the answer and appear as returned sources.

**Acceptance Scenarios**:

1. **Given** indexed documents from multiple sources, **When** a chat request
   includes one source filter, **Then** only chunks from documents with that source
   are eligible for retrieval.
2. **Given** indexed documents with different tags, **When** a chat request includes
   one or more tag filters, **Then** only chunks from documents matching the requested
   tags are eligible for retrieval.
3. **Given** no documents match the requested filters, **When** a grounded chat
   request is made, **Then** the answer clearly behaves as having no retrieved
   context and does not cite unrelated documents.

---

### User Story 2 - Manage Document Metadata (Priority: P2)

As an API consumer, I want to edit document metadata such as title, source, and tags
so the knowledge base can stay organized after documents are ingested.

**Why this priority**: Retrieval filters depend on clean metadata, and metadata often
needs correction after upload.

**Independent Test**: Update metadata for an existing document, retrieve the document
listing or detail, and verify that the updated metadata is visible and usable by
filtered chat requests.

**Acceptance Scenarios**:

1. **Given** an indexed document, **When** its title, source, or tags are updated,
   **Then** later document reads show the new metadata.
2. **Given** metadata is updated for a document, **When** a filtered chat request
   uses the updated source or tags, **Then** the document is included or excluded
   according to the new metadata.
3. **Given** a caller references a document that does not exist, **When** metadata
   update is requested, **Then** the system returns a clear not-found outcome.

---

### User Story 3 - Inspect Indexed Chunks (Priority: P3)

As an API consumer, I want to inspect the chunks indexed for a document so I can
audit what content is available for retrieval and diagnose unexpected answers.

**Why this priority**: Chunk inspection improves transparency, but it does not block
metadata filtering or document organization.

**Independent Test**: Retrieve chunks for an indexed document and verify the returned
chunks are ordered, tied to the document, and contain enough preview content for audit.

**Acceptance Scenarios**:

1. **Given** an indexed document with multiple chunks, **When** chunks are requested,
   **Then** chunks are returned in chunk order with document metadata.
2. **Given** a document with no indexed chunks, **When** chunks are requested,
   **Then** the system returns an empty chunk list and the document metadata.
3. **Given** a caller references a document that does not exist, **When** chunks are
   requested, **Then** the system returns a clear not-found outcome.

---

### User Story 4 - Track and Reprocess Document Indexing (Priority: P4)

As an API consumer, I want to see document ingestion status and reprocess documents
so failed or stale indexed content can be corrected without deleting and uploading
from scratch.

**Why this priority**: Operational recovery matters once the knowledge base grows,
but it can follow filtering and metadata management.

**Independent Test**: Reprocess an existing document, verify status changes during
the operation, and verify that the final indexed chunks and metadata are available
after success or that failure is reported safely.

**Acceptance Scenarios**:

1. **Given** an indexed document, **When** reprocessing is requested, **Then** the
   system refreshes the indexed chunks and reports the latest status.
2. **Given** reprocessing fails, **When** the document is read, **Then** the document
   shows a failed status and a safe failure message.
3. **Given** document listing is requested, **When** documents have different
   ingestion outcomes, **Then** each document includes its current status.

### Edge Cases

- A chat request includes filters that match no documents.
- A chat request includes both source and tag filters.
- A document's metadata is changed while a chat request is using filters.
- A document is deleted after metadata or chunk inspection is requested.
- A document has tags with duplicate values or inconsistent casing.
- A reprocess request is made for a document already being reprocessed.
- Reprocessing fails because extracted content is empty.
- Reprocessing fails because embeddings cannot be generated.
- A failed document is included in filter criteria.
- Existing documents have no title, tags, or status from previous versions.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST allow document metadata updates for title, source,
  and tags.
- **FR-002**: The system MUST expose current document metadata when documents are
  listed or retrieved.
- **FR-003**: The system MUST expose an ingestion/indexing status for every
  document.
- **FR-004**: The system MUST support at least the statuses PROCESSING, INDEXED,
  and FAILED.
- **FR-005**: The system MUST expose a safe failure message for failed ingestion
  or reprocessing outcomes.
- **FR-006**: The system MUST allow callers to inspect chunks indexed for a
  specific document.
- **FR-007**: Chunk inspection MUST preserve chunk order for the selected document.
- **FR-008**: The system MUST allow callers to request document reprocessing.
- **FR-009**: Reprocessing MUST replace stale indexed chunks with the refreshed
  chunks when it succeeds.
- **FR-010**: Reprocessing failure MUST NOT leave unrelated documents or chunks in
  an inconsistent state.
- **FR-011**: Chat requests with RAG enabled MUST allow optional filtering by source.
- **FR-012**: Chat requests with RAG enabled MUST allow optional filtering by one
  or more tags.
- **FR-013**: When source and tags are both provided, retrieval MUST only use
  documents matching the combined filter criteria.
- **FR-014**: Filtered retrieval MUST NOT return sources from documents outside
  the requested filters.
- **FR-015**: Existing chat requests that do not provide filters MUST continue to
  use the existing unfiltered retrieval behavior.
- **FR-016**: The system MUST return clear not-found outcomes when a referenced
  document does not exist.
- **FR-017**: The system MUST reject invalid metadata updates with clear validation
  outcomes.
- **FR-018**: Failed or processing documents MUST NOT be eligible for retrieval
  unless they have successfully indexed chunks available.

### Quality Requirements

- **QR-001**: The feature MUST keep document metadata management, chunk inspection,
  reprocessing, retrieval filtering, and chat response behavior clearly separated.
- **QR-002**: The feature MUST keep failure messages safe for clients and must not
  expose secrets, hidden prompts, provider credentials, or full private document
  contents.
- **QR-003**: The feature MUST preserve existing document upload, listing, deletion,
  and chat behavior for clients that do not use the new metadata or filter fields.
- **QR-004**: The feature MUST define observable document status transitions so
  callers can diagnose ingestion and reprocessing outcomes.

### Key Entities *(include if feature involves data)*

- **Managed RAG Document**: A document available to the knowledge base. It includes
  filename, title, source, tags, ingestion status, timestamps, and safe failure
  information when applicable.
- **Indexed Chunk**: A searchable portion of a managed document. It includes chunk
  order, preview content, and document association.
- **RAG Retrieval Filter**: Optional chat request criteria that limit eligible
  documents by source and tags before sources are returned.
- **Reprocessing Job Result**: The outcome of refreshing a document's indexed
  chunks, including latest status and safe failure information.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A caller can update title, source, and tags for an existing document
  and see the updated values in subsequent document reads in 100% of tested cases.
- **SC-002**: Filtered chat requests return only sources that match requested source
  and tag filters in 100% of isolation tests.
- **SC-003**: Existing unfiltered RAG chat requests continue to return eligible
  document-grounded answers without requiring request changes.
- **SC-004**: A caller can retrieve ordered chunks for an indexed document with up
  to 500 chunks.
- **SC-005**: Reprocessing an indexed document updates its final status and indexed
  chunks in 100% of successful reprocess tests.
- **SC-006**: Failed ingestion or reprocessing outcomes expose a client-safe failure
  status and message in 100% of tested failure cases.
- **SC-007**: Unknown document references return a clear not-found outcome in 100%
  of metadata update, chunk inspection, and reprocess tests.

## Assumptions

- Source and tags are managed by API consumers and are not inferred automatically.
- Tags are treated case-insensitively for matching and duplicate tag values are
  normalized to one value.
- Reprocessing is synchronous for the first version; callers receive the final
  status when the request completes.
- Existing documents without explicit status are treated as indexed if they have
  available chunks.
- If original extracted document text is not available for reprocessing, the
  implementation will preserve or introduce enough stored text to support future
  reprocessing.
- Authentication and document ownership rules remain outside this feature because
  the current project does not define user authentication.
