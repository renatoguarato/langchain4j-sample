# Quickstart: Conversation Session Continuation

## Prerequisites
- Start the application with Docker Compose from the repository root:
  ```bash
  docker compose up --build
  ```
- Ensure PostgreSQL and Ollama are running.
- Set required environment variables for your provider, for example:
  ```bash
  export LLM_PROVIDER="groq"
  export LLM_BASE_URL="https://api.groq.com/openai/v1"
  export LLM_MODEL="llama-3.1-8b-instant"
  export GROQ_API_KEY="your-key"
  export EMBEDDING_MODEL="nomic-embed-text"
  export EMBEDDING_DIMENSIONS="768"
  ```

## Scenario 1: Create a new conversation session

```bash
curl -s --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "messages": [
      { "role": "USER", "content": "Olá, qual o status do meu pedido?" }
    ],
    "options": {
      "model": "llama-3.1-8b-instant",
      "temperature": 0.2,
      "maxTokens": 400
    },
    "rag": {
      "enabled": false
    }
  }'
```

Expected:
- Response includes `sessionId`.
- Response contains a chat answer to the user prompt.

## Scenario 2: Continue the same session

```bash
curl -s --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "sessionId": "<REPLACE_WITH_SESSION_ID>",
    "messages": [
      { "role": "USER", "content": "E se eu quiser mudar para a entrega expressa?" }
    ],
    "options": {
      "model": "llama-3.1-8b-instant",
      "temperature": 0.2,
      "maxTokens": 400
    },
    "rag": {
      "enabled": false
    }
  }'
```

Expected:
- Response reuses the same `sessionId`.
- Answer reflects the earlier user message and continues the same conversation context.

## Scenario 3: Invalid session handling

```bash
curl -s --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "sessionId": "invalid-session-id",
    "messages": [
      { "role": "USER", "content": "Isso é válido?" }
    ]
  }'
```

Expected:
- The server returns a 400-level validation error.
- The request is rejected without creating or mutating an existing session.

## Validation
- The first request should create a `sessionId` and persist the initial messages.
- The second request should reuse the same `sessionId` and preserve prior conversation history.
- The invalid session request should fail cleanly with an explicit error message.

## References
- Data model: `specs/001-conversation-sessions/data-model.md`
- API contract: `specs/001-conversation-sessions/contracts/chat-api.md`
