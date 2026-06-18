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

### Chat
- `GET /api/v1/health`
- `GET /api/v1/chat/config`
- `POST /api/v1/chat/completions` - Send chat message (with optional session support)

### Chat Sessions
- `POST /api/v1/chat/sessions` - Create a new chat session
- `GET /api/v1/chat/sessions` - List all chat sessions (with pagination)
- `GET /api/v1/chat/sessions/{sessionId}` - Get session details
- `DELETE /api/v1/chat/sessions/{sessionId}` - Delete a session and all its messages
- `GET /api/v1/chat/sessions/{sessionId}/messages` - Get message history for a session

### RAG (Retrieval-Augmented Generation)
- `POST /api/v1/rag/documents` - Upload a document
- `GET /api/v1/rag/documents` - List documents
- `DELETE /api/v1/rag/documents/{id}` - Delete a document
- `GET /api/v1/rag/health` - Check RAG service health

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

- `retrievalUsed`
- `sources`

## Chat Sessions

The API supports stateful chat conversations via sessions. Instead of sending the entire message history with each request, you can create a session and the server will maintain the conversation context.

### Create a new session:

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/sessions' \
  --header 'Content-Type: application/json' \
  --data '{
    "title": "My Conversation",
    "description": "Discussing LangChain4j features"
  }'
```

Response:
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "title": "My Conversation",
  "description": "Discussing LangChain4j features",
  "createdAt": "2024-06-17T10:00:00Z",
  "lastActivityAt": "2024-06-17T10:00:00Z"
}
```

### Send a message within a session (first message):

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "messages": [
      { "role": "USER", "content": "What is LangChain4j?" }
    ],
    "sessionId": "550e8400-e29b-41d4-a716-446655440000",
    "options": {
      "temperature": 0.7
    }
  }'
```

### Continue a conversation (subsequent messages):

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "messages": [],
    "sessionId": "550e8400-e29b-41d4-a716-446655440000",
    "options": {
      "temperature": 0.7
    }
  }'
```

When `messages` is empty and `sessionId` is provided, the API will automatically load the conversation history and continue from there.

### Get session message history:

```bash
curl --request GET 'http://localhost:8080/api/v1/chat/sessions/550e8400-e29b-41d4-a716-446655440000/messages'
```

### List all sessions:

```bash
curl --request GET 'http://localhost:8080/api/v1/chat/sessions?page=0&size=10'
```

### Delete a session:

```bash
curl --request DELETE 'http://localhost:8080/api/v1/chat/sessions/550e8400-e29b-41d4-a716-446655440000'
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

Chat Sessions:

```bash
export APP_AI_CHAT_SESSION_MESSAGE_HISTORY_WINDOW_SIZE="50"
export APP_AI_CHAT_SESSION_MAX_MESSAGES_PER_SESSION="10000"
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
