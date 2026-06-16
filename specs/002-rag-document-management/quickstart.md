# Quickstart: RAG Document Management

## Prerequisites

- Docker Compose is available.
- `GROQ_API_KEY` or another compatible provider key is configured.

## Start the Stack

```bash
export GROQ_API_KEY="your-key"
docker compose up --build
```

The API is available at `http://localhost:8080`.

## Upload a Document With Metadata

```bash
curl --request POST 'http://localhost:8080/api/v1/rag/documents' \
  --form 'file=@documents/example-knowledge.txt' \
  --form 'title=Example Knowledge' \
  --form 'source=docs' \
  --form 'category=examples' \
  --form 'tags=java' \
  --form 'tags=langchain4j'
```

Expected outcome:

- HTTP `200`
- Response includes `status: "INDEXED"`, `title`, `source`, `category`, `tags`,
  `chunkCount`, `createdAt`, `updatedAt`, and `indexedAt`.

## Update Metadata

Replace `<DOCUMENT_ID>` with the uploaded document id.

```bash
curl --request PATCH 'http://localhost:8080/api/v1/rag/documents/<DOCUMENT_ID>' \
  --header 'Content-Type: application/json' \
  --data '{
    "title": "Updated Knowledge",
    "source": "policies",
    "category": "engineering",
    "tags": ["java", "backend", "rag"]
  }'
```

Expected outcome:

- HTTP `200`
- Response shows normalized metadata.

## Ask With a Source Filter

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "messages": [
      { "role": "USER", "content": "What does the uploaded document say?" }
    ],
    "rag": {
      "enabled": true,
      "topK": 4,
      "source": "policies"
    }
  }'
```

Expected outcome:

- HTTP `200`
- Returned `sources` only include documents whose source is `policies`.

## Ask With Tag Filters

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "messages": [
      { "role": "USER", "content": "Summarize the backend guidance." }
    ],
    "rag": {
      "enabled": true,
      "tags": ["backend", "rag"]
    }
  }'
```

Expected outcome:

- HTTP `200`
- Returned `sources` only include documents with at least one requested tag.

## Inspect Chunks

```bash
curl 'http://localhost:8080/api/v1/rag/documents/<DOCUMENT_ID>/chunks'
```

Expected outcome:

- HTTP `200`
- Chunks are returned in `chunkIndex` order with safe preview content.

## Reindex a Document

```bash
curl --request POST 'http://localhost:8080/api/v1/rag/documents/<DOCUMENT_ID>/reindex'
```

Expected outcome:

- HTTP `200`
- Response includes the latest document status.
- On success, `reindexed` is `true` and status is `INDEXED`.
- On failure, `reindexed` is `false`, status is `FAILED`, and `failureMessage` is safe.

## Verify Backward Compatibility

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "messages": [
      { "role": "USER", "content": "What documents are available?" }
    ],
    "rag": {
      "enabled": true,
      "topK": 4
    }
  }'
```

Expected outcome:

- Existing unfiltered RAG behavior still works without `source` or `tags`.
