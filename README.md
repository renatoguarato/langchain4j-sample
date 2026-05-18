# Generative Chat API with Spring Boot, LangChain4j, RAG, and pgvector

REST API in Java 21 with Spring Boot for chat completions and document-grounded answers.

## Stack

- Spring Boot 3
- LangChain4j
- Groq or another OpenAI-compatible chat provider
- PostgreSQL with `pgvector`
- Ollama for local embeddings
- MVC structure with controller, service, config, exception handling, and RAG components

## Endpoints

- `GET /api/v1/health`
- `GET /api/v1/chat/config`
- `POST /api/v1/chat/completions`
- `POST /api/v1/rag/documents`
- `GET /api/v1/rag/documents`
- `DELETE /api/v1/rag/documents/{id}`
- `GET /api/v1/rag/health`

## Run With Docker Compose

Set the external chat provider key:

```bash
export GROQ_API_KEY="your-key"
```

Start the full stack:

```bash
docker compose up --build
```

The compose stack starts:

- `app` on `http://localhost:8080`
- `postgres` on `localhost:5432`
- `ollama` on `http://localhost:11434`

On first startup, `ollama-init` pulls the embedding model defined by `EMBEDDING_MODEL` and the app waits for it before starting.

## Example Flow

Start a reusable chat session:

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/sessions' \
  --header 'Content-Type: application/json' \
  --data '{"title":"LangChain4j questions"}'
```

The response includes `sessionId`. You can also omit `sessionId` on the first
completion request and the API will create a session implicitly.

Upload a knowledge document:

```bash
curl --request POST 'http://localhost:8080/api/v1/rag/documents' \
  --form 'file=@documents/knowledge.txt' \
  --form 'source=docs'
```

Ask a grounded question:

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "sessionId": "replace-with-session-id",
    "messages": [
      { "role": "USER", "content": "What does the uploaded document say about LangChain4j?" }
    ],
    "rag": {
      "enabled": true,
      "topK": 4
    },
    "options": {
      "model": "llama-3.1-8b-instant",
      "temperature": 0.2,
      "maxTokens": 400
    }
  }'
```

The response now includes:

- `session`
- `retrievalUsed`
- `sources`

Continue the same conversation:

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "sessionId": "replace-with-session-id",
    "messages": [
      { "role": "USER", "content": "Can you summarize that in one sentence?" }
    ]
  }'
```

Inspect session history:

```bash
curl 'http://localhost:8080/api/v1/chat/sessions/replace-with-session-id/messages'
```

## Main Configuration

Chat model:

```bash
export LLM_PROVIDER="groq"
export LLM_BASE_URL="https://api.groq.com/openai/v1"
export LLM_MODEL="llama-3.1-8b-instant"
export GROQ_API_KEY="your-key"
```

Embeddings and RAG:

```bash
export EMBEDDING_MODEL="nomic-embed-text"
export EMBEDDING_DIMENSIONS="768"
export APP_RAG_TOP_K="4"
export APP_RAG_MIN_SCORE="0.15"
```

Database:

```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/generative_chat"
export SPRING_DATASOURCE_USERNAME="app"
export SPRING_DATASOURCE_PASSWORD="app"
```

## Notes

- The app keeps chat generation external and runs embeddings locally through Ollama.
- v1 ingestion is text-first and supports `txt`, `md`, `json`, `csv`, and `xml`.
- The schema is initialized from [`src/main/resources/schema.sql`](/Users/renato.guarato/Documents/Projetos/langchain4j-sample/src/main/resources/schema.sql).
- There is no Gradle wrapper in this repository. The provided [`Dockerfile`](/Users/renato.guarato/Documents/Projetos/langchain4j-sample/Dockerfile) gives a reproducible build path.
