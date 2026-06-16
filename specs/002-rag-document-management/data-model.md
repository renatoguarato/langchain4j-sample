# Data Model: RAG Document Management

## Managed RAG Document

Represents one document available to the RAG knowledge base.

### Fields

- `id`: internal numeric identifier.
- `filename`: original uploaded filename.
- `content_type`: uploaded content type.
- `title`: optional client-managed display title.
- `source`: client-managed source label, required with default `upload`.
- `category`: optional client-managed category.
- `tags`: normalized lowercase list of client-managed tags.
- `status`: ingestion/indexing state, one of `PROCESSING`, `INDEXED`, or `FAILED`.
- `failure_message`: optional safe client-visible failure message.
- `extracted_text`: text extracted from the uploaded document for future reindexing.
- `created_at`: document creation timestamp.
- `updated_at`: latest metadata or indexing update timestamp.
- `indexed_at`: latest successful indexing timestamp.

### Relationships

- One managed RAG document has many indexed chunks.

### Validation Rules

- `filename`, `content_type`, `source`, `status`, `created_at`, and `updated_at` are
  required.
- `title`, `source`, and `category` must be trimmed when accepted.
- `source` must not be blank after normalization.
- Tags must be trimmed, lowercased, de-duplicated, and stored without empty values.
- `failure_message` must not include secrets, hidden prompts, provider credentials, or
  full private document contents.

### State Transitions

```text
PROCESSING -> INDEXED
PROCESSING -> FAILED
INDEXED -> PROCESSING -> INDEXED
INDEXED -> PROCESSING -> FAILED
FAILED -> PROCESSING -> INDEXED
FAILED -> PROCESSING -> FAILED
```

Successful upload creates a document that reaches `INDEXED`. Failed upload or reindex
must leave the document visible with `FAILED` when a document record exists.

## Indexed Chunk

Represents a searchable chunk for one managed document.

### Fields

- `id`: internal numeric identifier.
- `document_id`: owning document identifier.
- `chunk_index`: zero-based position within the document.
- `content`: chunk text.
- `embedding`: vector representation used for similarity search.
- `created_at`: chunk creation timestamp.

### Relationships

- Many indexed chunks belong to one managed RAG document.

### Validation Rules

- `document_id`, `chunk_index`, `content`, `embedding`, and `created_at` are required.
- `chunk_index` must be unique within a document.
- Chunks belonging to non-indexed documents are not eligible for retrieval.

## RAG Retrieval Filter

Represents optional chat request constraints for retrieval.

### Fields

- `source`: optional exact source label.
- `tags`: optional normalized tag list.

### Validation Rules

- Filters are optional.
- If `source` is present, it must not be blank after trimming.
- If `tags` is present, empty tags are ignored and duplicates are removed.
- When both source and tags are present, a document must match the source and at least
  one requested tag to be eligible.

## Reprocessing Result

Represents the outcome returned after a reprocess request.

### Fields

- `document`: latest managed document metadata.
- `reindexed`: boolean indicating whether chunks were refreshed successfully.
- `message`: safe client-visible outcome message.

### Validation Rules

- `document` and `message` are required.
- `reindexed` is true only when the document ends in `INDEXED`.

## Proposed Schema Changes

```sql
alter table knowledge_document
    add column if not exists title varchar(255),
    add column if not exists category varchar(255),
    add column if not exists tags text[] not null default '{}',
    add column if not exists status varchar(32) not null default 'INDEXED',
    add column if not exists failure_message varchar(500),
    add column if not exists extracted_text text,
    add column if not exists updated_at timestamp with time zone,
    add column if not exists indexed_at timestamp with time zone;

update knowledge_document
set updated_at = coalesce(updated_at, created_at),
    indexed_at = coalesce(indexed_at, created_at)
where updated_at is null or indexed_at is null;

create index if not exists idx_knowledge_document_source
    on knowledge_document(source);

create index if not exists idx_knowledge_document_status
    on knowledge_document(status);

create index if not exists idx_knowledge_document_tags_gin
    on knowledge_document using gin(tags);

create unique index if not exists idx_knowledge_chunk_document_index
    on knowledge_chunk(document_id, chunk_index);
```
